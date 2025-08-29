package net.benyghil.smartcaidatbackend.citizen.domain.aggregate;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.*;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.UserBuilder;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.jilt.Builder;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Builder
public class Citizen {

    private CitizenLastName lastName;

    private CitizenFirstname firstname;

    private CitizenEmail email;

    private CitizenPublicId publicId;

    private CitizenImageUrl imageUrl;

    private Instant lastModifiedDate;

    private Instant createdDate;

    private Long dbId;
    private CitizenAddress address;
    private CitizenDateBirth  dateBirth;
    private CitizenIdcs idcs;
    private CitizenPhone phone;
    private CitizenMaritalStatus maritalStatus;
    private CitizenCin cin;
    private CitizenGender gender;

    public Citizen(CitizenLastName lastName, CitizenFirstname firstname, CitizenEmail email, CitizenPublicId publicId, CitizenImageUrl imageUrl, Instant lastModifiedDate, Instant createdDate, Long dbId, CitizenAddress address, CitizenDateBirth dateBirth, CitizenIdcs idcs, CitizenPhone phone, CitizenMaritalStatus maritalStatus, CitizenCin cin, CitizenGender gender) {
        this.assertMandatoryFields(firstname, phone, address, dateBirth, maritalStatus);
        this.lastName = lastName;
        this.firstname = firstname;
        this.email = email;
        this.publicId = publicId;
        this.imageUrl = imageUrl;
        this.lastModifiedDate = lastModifiedDate;
        this.createdDate = createdDate;
        this.dbId = dbId;
        this.address = address;
        this.dateBirth = dateBirth;
        this.idcs = idcs;
        this.phone = phone;
        this.maritalStatus = maritalStatus;
        this.cin = cin;
        this.gender = gender;
    }


    private void assertMandatoryFields(CitizenFirstname firstname,
                                       CitizenPhone phone,
                                       CitizenAddress address,
                                       CitizenDateBirth dateBirth,
                                       CitizenMaritalStatus status
                                       ) {
        Assert.notNull("firstname", firstname);
        Assert.notNull("phone", phone);
        Assert.notNull("address", address);
        Assert.notNull("dateBirth", dateBirth);
        Assert.notNull("Marital Status", status);
    }

    public void updateFromCitizen(Citizen citizen) {
        this.email = citizen.email;
        this.lastName = citizen.lastName;
        this.firstname = citizen.firstname;
        this.imageUrl = citizen.imageUrl;
        this.address = citizen.address;
        this.maritalStatus = citizen.maritalStatus;
        this.dateBirth = citizen.dateBirth;
        this.cin = citizen.cin;
        this.gender = citizen.gender;
        this.idcs = citizen.idcs;
        this.phone = citizen.phone;
        this.lastModifiedDate = Instant.now();
    }

    public void initDefaultFields() {
        this.publicId = new CitizenPublicId(UUID.randomUUID());
    }

    public static Citizen withPublicId(UUID publicId, CitizenRepository citizenRepository) {
        // Vérif Citizen
        Optional<Citizen> citizen = citizenRepository.get(new CitizenPublicId(publicId));
        if (citizen.isEmpty()) {
            throw new IllegalArgumentException("Citizen with ID " + publicId + " does not exist.");
        }
        return citizen.get();
    }

    public CitizenLastName getLastName() {
        return lastName;
    }

    public CitizenFirstname getFirstname() {
        return firstname;
    }

    public CitizenEmail getEmail() {
        return email;
    }

    public CitizenPublicId getPublicId() {
        return publicId;
    }

    public CitizenImageUrl getImageUrl() {
        return imageUrl;
    }

    public Instant getLastModifiedDate() {
        return lastModifiedDate;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public Long getDbId() {
        return dbId;
    }

    public CitizenAddress getAddress() {
        return address;
    }

    public CitizenDateBirth getDateBirth() {
        return dateBirth;
    }

    public CitizenIdcs getIdcs() {
        return idcs;
    }

    public CitizenPhone getPhone() {
        return phone;
    }

    public CitizenMaritalStatus getMaritalStatus() {
        return maritalStatus;
    }

    public CitizenCin getCin() {
        return cin;
    }

    public CitizenGender getGender() {
        return gender;
    }

    @Override
    public String toString() {
        return STR."Citizen{lastName=\{lastName}, firstname=\{firstname}, email=\{email}, publicId=\{publicId}, imageUrl=\{imageUrl}, lastModifiedDate=\{lastModifiedDate}, createdDate=\{createdDate}, dbId=\{dbId}, address=\{address}, dateBirth=\{dateBirth}, idcs=\{idcs}, phone=\{phone}, maritalStatus=\{maritalStatus}, cin=\{cin}, gender=\{gender}}";
    }
}
