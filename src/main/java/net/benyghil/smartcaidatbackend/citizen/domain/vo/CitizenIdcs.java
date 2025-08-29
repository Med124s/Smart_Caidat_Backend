package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import java.util.Objects;

public record CitizenIdcs(Long value) {

    public CitizenIdcs {
        Objects.requireNonNull(value, "L'IDCS ne peut pas être null");

        // Vérifie que c'est un nombre à 10 chiffres
        if (value < 1_000_000_000L || value > 9_999_999_999L) {
            throw new IllegalArgumentException("L'IDCS doit être un nombre à 10 chiffres");
        }
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
