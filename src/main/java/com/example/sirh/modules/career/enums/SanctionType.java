package com.example.sirh.modules.career.enums;

import lombok.Getter;

/**
 * Échelle des sanctions disciplinaires de la fonction publique marocaine
 * (Statut général, dahir n° 1-58-008, art. 66).
 *
 * <p>Le {@code degre} distingue les sanctions du 1er degré (mineures, sans
 * incidence sur la carrière) du 2e degré (qui touchent l'avancement, l'échelon
 * ou mettent fin aux fonctions). Il est dérivé du type et stocké sur l'acte
 * pour faciliter le filtrage.
 */
@Getter
public enum SanctionType {

    AVERTISSEMENT("Avertissement", 1),
    BLAME("Blâme", 1),
    RADIATION_TABLEAU_AVANCEMENT("Radiation du tableau d'avancement", 2),
    ABAISSEMENT_ECHELON("Abaissement d'échelon", 2),
    EXCLUSION_TEMPORAIRE("Exclusion temporaire de fonctions", 2),
    RETROGRADATION("Rétrogradation", 2),
    REVOCATION_SANS_SUSPENSION_DROITS("Révocation sans suspension des droits à pension", 2),
    REVOCATION_AVEC_SUSPENSION_DROITS("Révocation avec suspension des droits à pension", 2);

    private final String label;
    private final int degre;

    SanctionType(String label, int degre) {
        this.label = label;
        this.degre = degre;
    }
}
