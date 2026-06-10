package com.example.sirh.shared.config;

import com.example.sirh.modules.auth.security.JwtAccessDeniedHandler;
import com.example.sirh.modules.auth.security.JwtAuthFilter;
import com.example.sirh.modules.auth.security.JwtAuthenticationEntryPoint;
import com.example.sirh.modules.auth.security.RateLimitFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimitFilter rateLimitFilter;
    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        // --- Public ---
                        .requestMatchers("/api/auth/login", "/api/auth/refresh").permitAll()
                        .requestMatchers("/api/onboarding-invitations/validate", "/api/onboarding-invitations/activate").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                        // --- Admin-only ---
                        .requestMatchers("/api/seed/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/avancements/me").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/avancements/**").hasRole("ADMIN")
                        .requestMatchers("/api/mouvements/me").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/mouvements/**").hasRole("ADMIN")
                        // Actes administratifs (refonte) : l'agent lit ses propres actes + référentiels,
                        // toute écriture/transition est réservée à l'ADMIN (ownership vérifiée au service).
                        .requestMatchers("/api/actes/sanctions/me").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/actes/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/actes/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/echelons/**").authenticated()
                        .requestMatchers("/api/echelons/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/echelles/**").authenticated()
                        .requestMatchers("/api/echelles/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/grades/**").authenticated()
                        .requestMatchers("/api/grades/**").hasRole("ADMIN")
                        .requestMatchers("/api/primes/**").hasRole("ADMIN")
                        .requestMatchers("/api/matricules/**").hasRole("ADMIN")
                        .requestMatchers("/api/distinctions/**").hasRole("ADMIN")
                        .requestMatchers("/api/caisses/**").hasRole("ADMIN")
                        .requestMatchers("/api/diplomes/**").hasAnyRole("AGENT", "ADMIN")
                        // Agents can read/create/upload their own documents; admin can manage all.
                        // Ownership and ADMIN-only operations (validate/reject) are enforced at the
                        // service layer via AgentDocumentScopeGuard.
                        .requestMatchers("/api/agent-documents/**").hasAnyRole("AGENT", "ADMIN")
                        // Référentiels diplômes : lecture pour Agent, écriture pour Admin
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/types-etablissement/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/types-etablissement/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/formations-initiales/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/formations-initiales/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/etablissements/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/etablissements/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/niveaux-diplome/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/niveaux-diplome/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/specialites/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/specialites/**").hasRole("ADMIN")
                        .requestMatchers("/api/prets-financiers/**").hasRole("ADMIN")
                        .requestMatchers("/api/anciennetes/**").hasRole("ADMIN")
                        .requestMatchers("/api/communications/**").hasRole("ADMIN")
                        .requestMatchers("/api/services-anterieurs/**").hasRole("ADMIN")
                        .requestMatchers("/api/conges-maternite/**").hasRole("ADMIN")
                        .requestMatchers("/api/accidents-maladie/**").hasRole("ADMIN")
                        .requestMatchers("/api/actes-visa/**").hasRole("ADMIN")
                        .requestMatchers("/api/indemnites-permanentes/**").hasRole("ADMIN")
                        .requestMatchers("/api/indemnites-complementaires/**").hasRole("ADMIN")
                        .requestMatchers("/api/conges-absence/**").hasRole("ADMIN")
                        .requestMatchers("/api/familles-professionnelles/**").hasRole("ADMIN")
                        .requestMatchers("/api/sous-familles/**").hasRole("ADMIN")
                        .requestMatchers("/api/familles-emploi/**").hasRole("ADMIN")
                        .requestMatchers("/api/emplois/**").hasRole("ADMIN")
                        .requestMatchers("/api/groupes-competences/**").hasRole("ADMIN")
                        .requestMatchers("/api/competences/**").hasRole("ADMIN")
                        .requestMatchers("/api/competence-notations/**").hasRole("ADMIN")
                        .requestMatchers("/api/postes/**").hasRole("ADMIN")
                        .requestMatchers("/api/activites/**").hasRole("ADMIN")
                        .requestMatchers("/api/fonctions/**").hasRole("ADMIN")
                        // Lecture du solde par l'agent sur ses propres données (ownership vérifiée au niveau service)
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/soldes-conges/agent/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/soldes-conges/**").hasRole("ADMIN")

                        // --- Admin + Responsable ---
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/agents/search").hasAnyRole("AGENT", "ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/agents/*/full").hasAnyRole("AGENT", "ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/agents/*/profile-picture").hasAnyRole("AGENT", "ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers("/api/agents/**").hasAnyRole("ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers("/api/notes-annuelles/**").hasAnyRole("ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers("/api/gestion-organisationelle/**").hasAnyRole("ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers("/api/affectations-agent-poste/**").hasAnyRole("ADMIN", "RESPONSABLE_UNITE")
                        .requestMatchers("/api/historique-affectations/**").hasAnyRole("ADMIN", "RESPONSABLE_UNITE")

                        // --- Agent + Admin ---
                        .requestMatchers("/api/mes-competences/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/situation-actuelle/**").hasAnyRole("AGENT", "ADMIN")
                        .requestMatchers("/api/formations/**").hasAnyRole("AGENT", "ADMIN")

                        // --- Holidays & Leave types: read = all authenticated, write = admin ---
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/jours-feries/**").authenticated()
                        .requestMatchers("/api/jours-feries/**").hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/types-conge/**").authenticated()
                        .requestMatchers("/api/types-conge/**").hasRole("ADMIN")

                        // --- Demandes modifications: agent submits + reads own, admin manages ---
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/demandes-modifications").hasRole("AGENT")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/demandes-modifications/me").hasRole("AGENT")
                        .requestMatchers("/api/demandes-modifications/**").hasAnyRole("AGENT", "ADMIN")

                        // --- Agent self-edit (adresse, professionnel) ---
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/agents/me/adresses").hasRole("AGENT")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/agents/me/coordonnees-professionnelles").hasRole("AGENT")
                        .requestMatchers("/api/me/onboarding/**").hasRole("AGENT")
                        .requestMatchers("/api/me/onboarding").hasRole("AGENT")

                        // --- AI assistant: any authenticated role ---
                        .requestMatchers("/api/assistant/**").hasAnyRole("AGENT", "RESPONSABLE_UNITE", "ADMIN")

                        // --- All authenticated roles ---
                        .requestMatchers("/api/demandes-conges/**").hasAnyRole("AGENT", "RESPONSABLE_UNITE", "ADMIN")
                        .requestMatchers("/api/demandes-attestations/**").hasAnyRole("AGENT", "RESPONSABLE_UNITE", "ADMIN")

                        // --- Catch-all: must be authenticated ---
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
