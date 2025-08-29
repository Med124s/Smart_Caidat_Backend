package net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity;

import jakarta.persistence.*;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.CitizenBuilder;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Gender;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.MaritalStatus;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.*;
import net.benyghil.smartcaidatbackend.shared.jpa.AbstractAuditingEntity;
import org.hibernate.annotations.UuidGenerator;
import org.jilt.Builder;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "citoyen")
@Builder
public class CitizenEntity extends AbstractAuditingEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "citoyenSequenceGenerator")
    @SequenceGenerator(name = "citoyenSequenceGenerator", sequenceName = "citoyen_sequence", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false)
    @UuidGenerator
    private UUID publicId;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "email", length = 255, unique = true)
    private String email;

    @Column(name = "image_url", length = 256)
    private String imageUrl;

    @Column(name = "cin", length = 10, unique = true)
    private String cin;

    @Column(name = "idcs", length = 10, unique = true)
    private Long idcs;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "gender", length = 10)
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(name = "marital_status", length = 20)
    @Enumerated(EnumType.STRING)
    private MaritalStatus maritalStatus;

    @Column(name = "date_birth")
    private LocalDate dateBirth;

    public CitizenEntity(Long id, UUID publicId, String firstName, String lastName, String email, String imageUrl, String cin, Long idcs, String phone, String address,
                         Gender gender, MaritalStatus maritalStatus, LocalDate dateBirth) {
        this.id = id;
        this.publicId = publicId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.imageUrl = imageUrl;
        this.cin = cin;
        this.idcs = idcs;
        this.phone = phone;
        this.address = address;
        this.gender = gender;
        this.maritalStatus = maritalStatus;
        this.dateBirth = dateBirth;
    }

    public CitizenEntity() {

    }

    public static CitizenEntity from(Citizen citizen) {
        CitizenEntityBuilder builder = CitizenEntityBuilder.citizenEntity();

        if (citizen.getDbId() != null) {
            builder.id(citizen.getDbId());
        }

        if (citizen.getPublicId() != null) {
            builder.publicId(citizen.getPublicId().value());
        }

        if (citizen.getFirstname() != null) {
            builder.firstName(citizen.getFirstname().value());
        }

        if (citizen.getLastName() != null) {
            builder.lastName(citizen.getLastName().value());
        }

        if (citizen.getEmail() != null) {
            builder.email(citizen.getEmail().value());
        }

        if (citizen.getImageUrl() != null) {
            builder.imageUrl(citizen.getImageUrl().value());
        }

        if (citizen.getCin() != null) {
            builder.cin(citizen.getCin().value());
        }

        if (citizen.getIdcs() != null) {
            builder.idcs(citizen.getIdcs().value());
        }

        if (citizen.getPhone() != null) {
            builder.phone(citizen.getPhone().value());
        }

        if (citizen.getAddress() != null) {
            builder.address(citizen.getAddress().value());
        }

        if (citizen.getGender() != null) {
            builder.gender(Gender.valueOf(String.valueOf(citizen.getGender().value())));
        }

        if (citizen.getMaritalStatus() != null) {
            builder.maritalStatus(MaritalStatus.valueOf(String.valueOf(citizen.getMaritalStatus().value())));
        }

        if (citizen.getDateBirth() != null) {
            builder.dateBirth(citizen.getDateBirth().value());
        }

        return builder.build();
    }
    public static Citizen to(CitizenEntity entity) {
        CitizenBuilder builder = CitizenBuilder.citizen();

        if (entity.getId() != null) {
            builder.dbId(entity.getId());
        }

        if (entity.getPublicId() != null) {
            builder.publicId(new CitizenPublicId(entity.getPublicId()));
        }

        if (entity.getFirstName() != null) {
            builder.firstname(new CitizenFirstname(entity.getFirstName()));
        }

        if (entity.getLastName() != null) {
            builder.lastName(new CitizenLastName(entity.getLastName()));
        }

        if (entity.getEmail() != null) {
            builder.email(new CitizenEmail(entity.getEmail()));
        }

        if (entity.getImageUrl() != null) {
            builder.imageUrl(new CitizenImageUrl(entity.getImageUrl()));
        }

        if (entity.getCin() != null) {
            builder.cin(new CitizenCin(entity.getCin()));
        }

        if (entity.getIdcs() != null) {
            builder.idcs(new CitizenIdcs(entity.getIdcs()));
        }

        if (entity.getPhone() != null) {
            builder.phone(new CitizenPhone(entity.getPhone()));
        }

        if (entity.getAddress() != null) {
            builder.address(new CitizenAddress(entity.getAddress()));
        }

        if (entity.getGender() != null) {
            builder.gender(new CitizenGender(entity.getGender())); // ✅ correct
        }

        if (entity.getMaritalStatus() != null) {
            builder.maritalStatus(new CitizenMaritalStatus(entity.getMaritalStatus()));
        }

        if (entity.getDateBirth() != null) {
            builder.dateBirth(new CitizenDateBirth(entity.getDateBirth())); // ou .format(DateTimeFormatter.ISO_DATE)
        }

        return builder.build();
    }


    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public Long getIdcs() {
        return idcs;
    }

    public void setIdcs(Long idcs) {
        this.idcs = idcs;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public MaritalStatus getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(MaritalStatus maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public LocalDate getDateBirth() {
        return dateBirth;
    }

    public void setDateBirth(LocalDate dateBirth) {
        this.dateBirth = dateBirth;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CitizenEntity that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(publicId, that.publicId) && Objects.equals(firstName, that.firstName) && Objects.equals(email, that.email) && Objects.equals(cin, that.cin) && Objects.equals(idcs, that.idcs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, publicId, firstName, email, cin, idcs);
    }
}