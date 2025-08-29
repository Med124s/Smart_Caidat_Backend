package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record CitizenDateBirth(LocalDate value) {

    public CitizenDateBirth {
        if (value == null) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être nulle.");
        }

        // Optionnel : validation que la date n’est pas dans le futur
        if (value.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être dans le futur.");
        }
    }

    public static CitizenDateBirth from(String raw) {
        try {
            return new CitizenDateBirth(LocalDate.parse(raw));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide : " + raw);
        }
    }

    @Override
    public String toString() {
        return value.toString(); // ou formatter la date
    }
}
