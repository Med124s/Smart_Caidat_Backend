package net.benyghil.smartcaidatbackend.citizen.domain.repository;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenEmail;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenIdcs;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CitizenRepository {

    Citizen save(Citizen citizen);

    Optional<Citizen> get(CitizenPublicId userPublicId);

    List<Citizen> getAllByPublicIds(Set<CitizenPublicId> userPublicIds);

    Page<Citizen> search(Pageable pageable, String query);

    void delete(Citizen citizen);

}
