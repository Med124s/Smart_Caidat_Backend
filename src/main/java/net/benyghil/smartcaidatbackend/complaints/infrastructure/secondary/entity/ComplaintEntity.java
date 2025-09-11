package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity;
import jakarta.persistence.*;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.*;


@Table(name = "complaint")
@Entity
public class ComplaintEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "complaint_seq")
    @SequenceGenerator(name = "complaint_seq", sequenceName = "complaint_sequence", allocationSize = 1)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, columnDefinition = "UUID")
    private UUID publicId;

    @Column(name = "title_complaint", nullable = false, length = 100)
    private String title;

    @Column(name = "type_complaint", nullable = false, length = 100)
    @Enumerated(EnumType.STRING)
    private EComplaintType type;

    @Column(name = "status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EComplaintStatus status;

    @Column(name = "reason")
    private String reason;

    @Column(name = "priority", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EComplaintPriority priority;

    @Column(name = "description")
    private String description;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime creationDate;
    @Column(name = "date_validation")
    private LocalDateTime validationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_owner_id", foreignKey = @ForeignKey(name = "fk_complaint_citizen_owner"))
    @org.hibernate.annotations.NotFound(action = org.hibernate.annotations.NotFoundAction.IGNORE)
    private CitizenEntity citizenOwner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_complaint_author"))
    private UserEntity author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_id", foreignKey = @ForeignKey(name = "fk_complaint_assigned"))
    private UserEntity assignedTo;


    public ComplaintEntity() {
    }

    public ComplaintEntity(Long id, UUID publicId, String title, EComplaintType type, EComplaintStatus status, String reason, EComplaintPriority priority, String description, LocalDateTime creationDate, LocalDateTime validationDate, CitizenEntity citizenOwner, UserEntity author, UserEntity assignedTo) {
        this.id = id;
        this.publicId = publicId;
        this.title = title;
        this.type = type;
        this.status = status;
        this.reason = reason;
        this.priority = priority;
        this.description = description;
        this.creationDate = creationDate;
        this.validationDate = validationDate;
        this.citizenOwner = citizenOwner;
        this.author = author;
        this.assignedTo = assignedTo;
    }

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public EComplaintType getType() {
        return type;
    }

    public void setType(EComplaintType type) {
        this.type = type;
    }

    public EComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(EComplaintStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public EComplaintPriority getPriority() {
        return priority;
    }

    public void setPriority(EComplaintPriority priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDateTime getValidationDate() {
        return validationDate;
    }

    public void setValidationDate(LocalDateTime validationDate) {
        this.validationDate = validationDate;
    }

    public CitizenEntity getCitizenOwner() {
        return citizenOwner;
    }

    public void setCitizenOwner(CitizenEntity citizenOwner) {
        this.citizenOwner = citizenOwner;
    }

    public UserEntity getAuthor() {
        return author;
    }

    public void setAuthor(UserEntity author) {
        this.author = author;
    }

    public UserEntity getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserEntity assignedTo) {
        this.assignedTo = assignedTo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComplaintEntity that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(publicId, that.publicId) && Objects.equals(title, that.title) && type == that.type && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, publicId, title, type, status);
    }
}
