package net.benyghil.smartcaidatbackend.citizen.infrastructure.primary;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import org.jilt.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record RestSearchCitizen(
        String lastName,
        String firstName,
        String email,
        UUID publicId,
        String imageUrl,
        String cin,
        String idcs,
        String phone,
        String address,
        String gender,
        String maritalStatus,
        String dateBirth,
        Instant lastSeen
) {
    public static RestSearchCitizen from(Citizen citizen) {
        return RestSearchCitizenBuilder.restSearchCitizen()
                .lastName(citizen.getLastName() != null ? citizen.getLastName().value() : null)
                .firstName(citizen.getFirstname() != null ? citizen.getFirstname().value() : null)
                .email(citizen.getEmail() != null ? citizen.getEmail().value() : null)
                .publicId(citizen.getPublicId() != null ? citizen.getPublicId().value() : null)
                .imageUrl(citizen.getImageUrl() != null ? citizen.getImageUrl().value() : null)
                .cin(citizen.getCin() != null ? citizen.getCin().value() : null)
                .idcs(citizen.getIdcs() != null ? String.valueOf(citizen.getIdcs().value()) : null)
                .phone(citizen.getPhone() != null ? citizen.getPhone().value() : null)
                .address(citizen.getAddress() != null ? citizen.getAddress().value() : null)
                .gender(citizen.getGender() != null ? citizen.getGender().value().name() : null)
                .maritalStatus(citizen.getMaritalStatus() != null ? citizen.getMaritalStatus().value().name() : null)
                .dateBirth(citizen.getDateBirth() != null ? citizen.getDateBirth().value().toString() : null)
                .lastSeen(citizen.getCreatedDate()) // ou `lastModifiedDate` si plus pertinent
                .build();
    }
}
