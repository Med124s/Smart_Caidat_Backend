package net.benyghil.smartcaidatbackend.citizen.domain.service;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public class CitizenReader {

    private final CitizenRepository citizenRepository;

    public CitizenReader(CitizenRepository citizenRepository) {
        this.citizenRepository = citizenRepository;
    }

    public Page<Citizen> search(Pageable pageable, String query) {
        Assert.notNull("pageable", pageable);
        if (query == null || query.isBlank()) {
            return citizenRepository.search(pageable, ""); // Tous les citoyens
        }
        return citizenRepository.search(pageable, query.trim());
    }

    public Optional<Citizen> getByPublicId(CitizenPublicId publicId) {
        Assert.notNull("publicId", publicId);
        return citizenRepository.get(publicId);
    }
}
