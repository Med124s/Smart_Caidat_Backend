package net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SpringDataCitizenRepository implements CitizenRepository {

    private final JpaCitizenRepository jpaCitizenRepository;

    public SpringDataCitizenRepository(JpaCitizenRepository jpaCitizenRepository) {
        this.jpaCitizenRepository = jpaCitizenRepository;
    }

    @Override
    public Citizen save(Citizen citizen) {
        CitizenEntity entity = CitizenEntity.from(citizen);
        CitizenEntity saved = jpaCitizenRepository.save(entity);
        return CitizenEntity.to(saved);
    }

    @Override
    public Optional<Citizen> get(CitizenPublicId userPublicId) {
        return jpaCitizenRepository
                .findByPublicId(userPublicId.value())
                .map(CitizenEntity::to);
    }

    @Override
    public List<Citizen> getAllByPublicIds(Set<CitizenPublicId> userPublicIds) {
        List<UUID> uuids = userPublicIds.stream()
                .map(CitizenPublicId::value)
                .toList();

        return jpaCitizenRepository
                .findByPublicIdIn(uuids)
                .stream()
                .map(CitizenEntity::to)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Citizen> search(Pageable pageable, String query) {
        return jpaCitizenRepository
                .search(pageable, query)
                .map(CitizenEntity::to);
    }

    @Override
    public void delete(Citizen citizen) {
        jpaCitizenRepository.delete(CitizenEntity.from(citizen));
    }
}
