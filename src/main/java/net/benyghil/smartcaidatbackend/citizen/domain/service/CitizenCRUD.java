package net.benyghil.smartcaidatbackend.citizen.domain.service;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class CitizenCRUD {

    private final CitizenRepository citizenRepository;

    public CitizenCRUD(CitizenRepository citizenRepository) {
        this.citizenRepository = citizenRepository;
    }

    public Citizen registerCitizen(Citizen citizenCreated) {
        Assert.notNull("citizenCreated", citizenCreated);
        citizenCreated.initDefaultFields(); // Générer publicId s’il n’est pas défini
        citizenRepository.save(citizenCreated);
        return citizenCreated;
    }


    public void deleteCitizensByPublicIds(List<UUID> publicIds) {
        Assert.notNull("publicIds", publicIds);

        Set<CitizenPublicId> citizenPublicIds = publicIds.stream()
                .map(CitizenPublicId::new)
                .collect(Collectors.toSet());

        List<Citizen> citizens = citizenRepository.getAllByPublicIds(citizenPublicIds);

        for (Citizen citizen : citizens) {
            citizenRepository.delete(citizen);
        }
    }
}
