package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto;

import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;

import java.util.UUID;

public class CitizenMini {
    private UUID publicId;
    private String cin;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;

    public CitizenMini(UUID publicId, String cin, String firstName, String lastName, String phone, String email) {
        this.publicId = publicId;
        this.cin = cin;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
    }

    public static CitizenMini fromEntity(CitizenEntity citizen) {
        return new CitizenMini(citizen.getPublicId(), citizen.getCin(), citizen.getFirstName(), citizen.getLastName(), citizen.getPhone(), citizen.getEmail());
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }
}
