package com.example.sirh.shared.exception;

import com.example.sirh.modules.auth.service.IAuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final IAuditLogService auditLogService;

    // ── Auth / Security exceptions ──────────────────────────────────────

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiError> handleAccountLocked(AccountLockedException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "Account Locked", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ApiError> handleInvalidRefreshToken(InvalidRefreshTokenException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request);
    }

    @ExceptionHandler(ForbiddenScopeException.class)
    public ResponseEntity<ApiError> handleForbiddenScope(ForbiddenScopeException ex, HttpServletRequest request) {
        String username = resolveCurrentUsername();
        auditLogService.logAction(username, "FORBIDDEN", "Accès refusé ou hors périmètre : " + ex.getMessage(), request);
        return buildResponse(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request);
    }

    // ── Business exceptions ─────────────────────────────────────────────

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiError> handleServiceUnavailable(ServiceUnavailableException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", ex.getMessage(), request);
    }

    // ── Validation exceptions ───────────────────────────────────────────

    /**
     * Table de correspondance entre noms techniques (Java) et libellés utilisateur.
     * Évite d'afficher "coordonneesBancaires.iban" dans un toast.
     */
    private static final Map<String, String> FIELD_LABELS = Map.ofEntries(
            Map.entry("matriculeId", "Matricule"),
            Map.entry("nom", "Nom"),
            Map.entry("prenom", "Prénom"),
            Map.entry("cin", "CIN"),
            Map.entry("sexe", "Sexe"),
            Map.entry("situation", "Situation familiale"),
            Map.entry("dateNaissance", "Date de naissance"),
            Map.entry("pprTuteur", "PPR du tuteur"),
            Map.entry("dateTutorat", "Date de tutorat"),
            Map.entry("adresses", "Adresses"),
            Map.entry("adresse", "Adresse"),
            Map.entry("type", "Type d'adresse"),
            Map.entry("codePostal", "Code postal"),
            Map.entry("ville", "Ville"),
            Map.entry("localite", "Localité"),
            Map.entry("pays", "Pays"),
            Map.entry("telephone", "Téléphone"),
            Map.entry("emailPro", "Email professionnel"),
            Map.entry("telFixe", "Téléphone fixe"),
            Map.entry("telPortable", "Téléphone portable"),
            Map.entry("bureau", "Bureau"),
            Map.entry("banque", "Banque"),
            Map.entry("iban", "IBAN"),
            Map.entry("rib", "RIB"),
            Map.entry("compte", "Compte"),
            Map.entry("conjoint", "Conjoint"),
            Map.entry("enfants", "Enfants"),
            Map.entry("niveauScolaire", "Niveau scolaire")
    );

    /**
     * Corps de requête illisible ou incompatible (JSON malformé, valeur inconnue pour une
     * énumération, date au mauvais format).
     *
     * <p>Sans ce gestionnaire, l'exception tombait dans le filet générique et remontait en
     * <b>500 accompagné d'une trace complète</b>, alors qu'il s'agit d'une erreur du client.
     * On renvoie désormais un 400 portant un message exploitable — pour une énumération, la
     * liste des valeurs acceptées.</p>
     */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(
            org.springframework.http.converter.HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        log.warn("Corps de requête invalide sur {} : {}", request.getRequestURI(), ex.getMessage());

        ApiError apiError = ApiError.of(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                describeUnreadableBody(ex),
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.badRequest().body(apiError);
    }

    /** Message lisible : on nomme le champ fautif et, pour une énumération, les valeurs admises. */
    private String describeUnreadableBody(org.springframework.http.converter.HttpMessageNotReadableException ex) {
        Throwable cause = ex.getMostSpecificCause();
        String text = cause == null ? "" : String.valueOf(cause.getMessage());

        Matcher enumMatch = Pattern
                .compile("from String \"([^\"]*)\".*?accepted for Enum class: \\[([^]]*)]", Pattern.DOTALL)
                .matcher(text);
        if (enumMatch.find()) {
            return "La valeur « " + enumMatch.group(1) + " » n'est pas reconnue. "
                    + "Valeurs acceptées : " + enumMatch.group(2) + ".";
        }
        return "Le format des données envoyées est invalide. Vérifiez les champs du formulaire.";
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    if (error instanceof FieldError fieldError) {
                        return humanLabel(fieldError.getField()) + " : " + fieldError.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .toList();

        // On expose les messages directement dans `message` pour que le front
        // puisse afficher des erreurs claires sans parser la liste `details`.
        String message = details.isEmpty()
                ? "Données invalides, veuillez vérifier les champs du formulaire."
                : String.join(" • ", details);

        ApiError apiError = ApiError.of(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Error",
                message,
                request.getRequestURI(),
                details
        );
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                    return humanLabel(field) + " : " + violation.getMessage();
                })
                .toList();

        String message = details.isEmpty()
                ? "Paramètres invalides."
                : String.join(" • ", details);

        ApiError apiError = ApiError.of(
                HttpStatus.BAD_REQUEST.value(),
                "Constraint Violation",
                message,
                request.getRequestURI(),
                details
        );
        return ResponseEntity.badRequest().body(apiError);
    }

    private String humanLabel(String fieldPath) {
        if (fieldPath == null || fieldPath.isEmpty()) return "Champ";
        // Prend le dernier segment pour les propriétés imbriquées (adresses[0].type -> type).
        String leaf = fieldPath;
        int dot = leaf.lastIndexOf('.');
        if (dot >= 0) leaf = leaf.substring(dot + 1);
        int bracket = leaf.indexOf('[');
        if (bracket >= 0) leaf = leaf.substring(0, bracket);
        return FIELD_LABELS.getOrDefault(leaf, fieldPath);
    }

    // ── Data integrity (database) ───────────────────────────────────────

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        String rootCause = ex.getMostSpecificCause().getMessage();
        log.error("DataIntegrityViolation on {}: {}", request.getRequestURI(), rootCause);

        String userMessage = extractReadableMessage(rootCause);
        ApiError error = ApiError.of(HttpStatus.CONFLICT.value(), "Database Conflict", userMessage, request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // ── Legacy catch for IllegalArgumentException ───────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
    }

    // ── Global fallback ─────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGlobalException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Une erreur interne est survenue. Veuillez réessayer.",
                request
        );
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private ResponseEntity<ApiError> buildResponse(HttpStatus status, String error, String message, HttpServletRequest request) {
        ApiError apiError = ApiError.of(status.value(), error, message, request.getRequestURI());
        return ResponseEntity.status(status).body(apiError);
    }

    private String resolveCurrentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymous";
    }

    private String extractReadableMessage(String rootCause) {
        if (rootCause == null) {
            return "Opération impossible : conflit de données en base.";
        }
        String lower = rootCause.toLowerCase();

        if (lower.contains("duplicate") || lower.contains("unique") || lower.contains("uk_") || lower.contains("uq_")) {
            return "Opération impossible : un enregistrement avec ces données existe déjà (violation de contrainte d'unicité).";
        }

        if (lower.contains("null") && (lower.contains("not-null") || lower.contains("not null") || lower.contains("cannot be null"))) {
            String column = extractColumnName(rootCause);
            if (column != null) {
                return "Opération impossible : le champ '" + column + "' est obligatoire et ne peut pas être vide.";
            }
            return "Opération impossible : un champ obligatoire est vide (violation de contrainte NOT NULL).";
        }

        if (lower.contains("foreign key") || lower.contains("fk_") || lower.contains("references")) {
            return "Opération impossible : référence vers une donnée inexistante ou suppression impossible (contrainte de clé étrangère).";
        }

        if (lower.contains("check constraint") || lower.contains("violates check constraint")) {
            String constraintName = extractConstraintName(rootCause);
            if (constraintName != null) {
                return "Opération impossible : valeur non autorisée (violation de contrainte CHECK '" + constraintName + "').";
            }
            return "Opération impossible : valeur non autorisée (violation de contrainte CHECK).";
        }

        if (lower.contains("too long") || lower.contains("value too long") || lower.contains("data truncation")) {
            // PostgreSQL : "value too long for type character varying(N)" (la colonne n'est pas nommée).
            // On expose au moins la limite N pour guider l'utilisateur. En temps normal cette erreur ne
            // doit plus survenir : les DTO portent désormais des @Size alignés sur les colonnes (message par champ).
            String max = extractVarcharLimit(rootCause);
            if (max != null) {
                return "Opération impossible : un champ dépasse la taille maximale autorisée (maximum "
                        + max + " caractères). Veuillez raccourcir la valeur saisie.";
            }
            return "Opération impossible : la valeur saisie dépasse la taille maximale autorisée.";
        }

        return "Opération impossible : conflit de données en base.";
    }

    private String extractColumnName(String message) {
        Matcher matcher = Pattern
                .compile("(?:column|property)\\s*[\"'`]([^\"'`]+)[\"'`]", Pattern.CASE_INSENSITIVE)
                .matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String extractConstraintName(String message) {
        Matcher matcher = Pattern
                .compile("check constraint\\s*[\"'`]([^\"'`]+)[\"'`]", Pattern.CASE_INSENSITIVE)
                .matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }

    /** Extrait la limite N d'un message de troncature ("character varying(N)" / "varchar(N)"). */
    private String extractVarcharLimit(String message) {
        Matcher matcher = Pattern
                .compile("(?:character varying|varchar)\\s*\\((\\d+)\\)", Pattern.CASE_INSENSITIVE)
                .matcher(message);
        return matcher.find() ? matcher.group(1) : null;
    }
}
