package net.benyghil.smartcaidatbackend.citizen.infrastructure.primary;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.CitizenBuilder;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Gender;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.MaritalStatus;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.*;
import org.jilt.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record RestCitizen(
        UUID publicId,
        String firstName,
        String lastName,
        String email,
        String imageUrl,
        String cin,
        String idcs,
        String phone,
        String address,
        String dateBirth,
        String gender,
        String maritalStatus
) {

    public RestCitizen withImageUrl(String newImageUrl) {
        return RestCitizenBuilder.restCitizen()
                .publicId(this.publicId)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .email(this.email)
                .imageUrl(newImageUrl)
                .cin(this.cin)
                .idcs(this.idcs)
                .phone(this.phone)
                .address(this.address)
                .dateBirth(this.dateBirth)
                .gender(this.gender)
                .maritalStatus(this.maritalStatus)
                .build();
    }


    public static RestCitizen from(Citizen citizen) {
        return RestCitizenBuilder.restCitizen()
                .publicId(citizen.getPublicId() != null ? citizen.getPublicId().value() : null)
                .firstName(citizen.getFirstname() != null ? citizen.getFirstname().value() : null)
                .lastName(citizen.getLastName() != null ? citizen.getLastName().value() : null)
                .email(citizen.getEmail() != null ? citizen.getEmail().value() : null)
                .imageUrl(citizen.getImageUrl() != null ? citizen.getImageUrl().value() : null)
                .cin(citizen.getCin() != null ? citizen.getCin().value() : null)
                .idcs(citizen.getIdcs() != null ? String.valueOf(citizen.getIdcs().value()) : null)
                .phone(citizen.getPhone() != null ? citizen.getPhone().value() : null)
                .address(citizen.getAddress() != null ? citizen.getAddress().value() : null)
                .dateBirth(citizen.getDateBirth() != null ? String.valueOf(citizen.getDateBirth().value()) : null)
                .gender(citizen.getGender() != null ? String.valueOf(citizen.getGender().value()) : null)
                .maritalStatus(citizen.getMaritalStatus() != null ? String.valueOf(citizen.getMaritalStatus().value()) : null)
                .build();
    }

    public static Citizen to(RestCitizen dto) {
        return CitizenBuilder.citizen()
                .publicId(dto.publicId() != null ? new CitizenPublicId(dto.publicId()) : new CitizenPublicId(UUID.randomUUID()))
                .firstname(dto.firstName() != null ? new CitizenFirstname(dto.firstName()) : null)
                .lastName(dto.lastName() != null ? new CitizenLastName(dto.lastName()) : null)
                .email(dto.email() != null ? new CitizenEmail(dto.email()) : null)
                .imageUrl(dto.imageUrl() != null ? new CitizenImageUrl(dto.imageUrl()) : null)
                .cin(dto.cin() != null ? new CitizenCin(dto.cin()) : null)
                .idcs(dto.idcs() != null ? new CitizenIdcs(Long.parseLong(dto.idcs())) : null)
                .phone(dto.phone() != null ? new CitizenPhone(dto.phone()) : null)
                .address(dto.address() != null ? new CitizenAddress(dto.address()) : null)
                .dateBirth(dto.dateBirth() != null ? new CitizenDateBirth(LocalDate.parse(dto.dateBirth())) : null)
                .gender(dto.gender() != null ? new CitizenGender(Gender.valueOf(dto.gender())) : null)
                .maritalStatus(dto.maritalStatus() != null ? new CitizenMaritalStatus(MaritalStatus.valueOf(dto.maritalStatus())) : null)
                .build();
    }


    @Override
    public String toString() {
        return STR."RestCitizen{publicId=\{publicId}, firstName='\{firstName}', lastName='\{lastName}', email='\{email}', imageUrl='\{imageUrl}', cin='\{cin}', idcs='\{idcs}', phone='\{phone}', address='\{address}', dateBirth='\{dateBirth}', gender='\{gender}', maritalStatus='\{maritalStatus}'}";
    }
}
