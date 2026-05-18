package com.example.sirh.modules.skills.enums;

import lombok.Getter;

@Getter
public enum NotationEnum {
    INUTILISABLE("Inutilisable"),
    ELEMENTAIRE("Elémentaire"),
    UTILE("Utile"),
    TRES_UTILE("Très utile");

    private final String label;

    NotationEnum(String label) {
        this.label = label;
    }
}
