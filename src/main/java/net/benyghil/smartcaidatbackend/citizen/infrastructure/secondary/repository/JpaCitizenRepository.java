package net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaCitizenRepository extends JpaRepository<CitizenEntity, Long> {

    @Query("""
    SELECT c FROM CitizenEntity c
    WHERE lower(c.lastName) LIKE lower(concat('%', :query, '%'))
       OR lower(c.firstName) LIKE lower(concat('%', :query, '%'))
       OR lower(c.cin) LIKE lower(concat('%', :query, '%'))
       OR cast(c.idcs as string) LIKE concat('%', :query, '%')
       OR lower(c.address) LIKE lower(concat('%', :query, '%'))
       OR lower(c.email) LIKE lower(concat('%', :query, '%'))
       OR cast(c.dateBirth as string) LIKE concat('%', :query, '%')
       OR lower(c.gender) LIKE lower(concat('%', :query, '%'))
       OR lower(c.maritalStatus) LIKE lower(concat('%', :query, '%'))
""")
    Page<CitizenEntity> search(Pageable pageable, @Param("query") String query);

    Optional<CitizenEntity> findByPublicId(UUID publicId);

    List<CitizenEntity> findByPublicIdIn(List<UUID> publicIds);
}
