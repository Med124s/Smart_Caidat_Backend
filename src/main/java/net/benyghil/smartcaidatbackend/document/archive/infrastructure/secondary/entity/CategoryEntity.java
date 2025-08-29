package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity;
import jakarta.persistence.*;
import net.benyghil.smartcaidatbackend.shared.jpa.AbstractAuditingEntity;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "archive_category")
public class CategoryEntity extends AbstractAuditingEntity<Long> {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "category_seq")
  @SequenceGenerator(
          name = "category_seq",
          sequenceName = "category_sequence",
          allocationSize = 1
  )
  private Long id;

  @Column(name = "public_id", unique = true, nullable = false, columnDefinition = "UUID")
  private UUID publicId;

  @Column(name = "name", nullable = false, length = 100)
  private String name;

  @Column(name = "description")
  private String description;

  @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  private Set<ArchiveDocumentEntity> archivesDocument;

  public CategoryEntity() {
  }

  public CategoryEntity(Long id, String name, UUID publicId, Set<ArchiveDocumentEntity> archivesDocument, String description) {
    this.id = id;
    this.name = name;
    this.publicId = publicId;
    this.archivesDocument = archivesDocument;
    this.description = description;
  }


  @Override
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public UUID getPublicId() {
    return publicId;
  }

  public void setPublicId(UUID publicId) {
    this.publicId = publicId;
  }

  public Set<ArchiveDocumentEntity> getProducts() {
    return archivesDocument;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setProducts(Set<ArchiveDocumentEntity> products) {
    this.archivesDocument = products;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof CategoryEntity that)) return false;
    return Objects.equals(publicId, that.publicId);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(publicId);
  }
}
