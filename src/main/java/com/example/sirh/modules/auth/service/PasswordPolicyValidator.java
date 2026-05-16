package com.example.sirh.modules.auth.service;

import com.example.sirh.shared.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 12;

    public void validate(String password, String username) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new BadRequestException("Le mot de passe doit contenir au moins 12 caractères.");
        }
        if (!password.chars().anyMatch(Character::isUpperCase)) {
            throw new BadRequestException("Le mot de passe doit contenir au moins une majuscule.");
        }
        if (!password.chars().anyMatch(Character::isLowerCase)) {
            throw new BadRequestException("Le mot de passe doit contenir au moins une minuscule.");
        }
        if (!password.chars().anyMatch(Character::isDigit)) {
            throw new BadRequestException("Le mot de passe doit contenir au moins un chiffre.");
        }
        if (password.chars().noneMatch(this::isSpecialCharacter)) {
            throw new BadRequestException("Le mot de passe doit contenir au moins un caractère spécial.");
        }
        if (username != null
                && !username.isBlank()
                && password.toLowerCase().contains(username.toLowerCase())) {
            throw new BadRequestException("Le mot de passe ne doit pas contenir le nom d'utilisateur.");
        }
    }

    private boolean isSpecialCharacter(int value) {
        return !Character.isLetterOrDigit(value) && !Character.isWhitespace(value);
    }
}
