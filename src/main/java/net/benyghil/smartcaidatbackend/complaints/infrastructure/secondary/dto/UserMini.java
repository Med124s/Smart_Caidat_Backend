package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto;

import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;

import java.util.UUID;

public class UserMini {
    private UUID publicId;
    private String username;
    private String firstName;
    private String lastName;

    public UserMini(UUID publicId, String username, String firstName, String lastName) {
        this.publicId = publicId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public static UserMini fromEntity(UserEntity userEntity) {
        return new UserMini(userEntity.getPublicId(), userEntity.getEmail(), userEntity.getFirstName(), userEntity.getLastName());
    }
    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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


}
