package net.benyghil.smartcaidatbackend.citizen.application;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.service.CitizenCRUD;
import net.benyghil.smartcaidatbackend.citizen.domain.service.CitizenReader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class CitizenApplicationService {

    private final CitizenCRUD citizenCRUD;
    private final CitizenReader citizenReader;

    public CitizenApplicationService(CitizenRepository citizenRepository) {
        this.citizenReader = new CitizenReader(citizenRepository);
        this.citizenCRUD = new CitizenCRUD(citizenRepository);
    }

    @Transactional(readOnly = true)
    public Page<Citizen> search(Pageable pageable, String query) {
        return citizenReader.search(pageable, query);
    }

    @Transactional
    public Citizen registerCitizen(Citizen citizen) {
        citizen.initDefaultFields(); // génère publicId si besoin
        return citizenCRUD.registerCitizen(citizen);
    }

    @Transactional
    public void updateCitizen(Citizen updatedCitizen) {
        Optional<Citizen> existing = citizenReader.getByPublicId(updatedCitizen.getPublicId());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Citizen with publicId " + updatedCitizen.getPublicId().value() + " not found");
        }
        Citizen citizen = existing.get();
        citizen.updateFromCitizen(updatedCitizen);
        citizenCRUD.registerCitizen(citizen); // save
    }

    @Transactional
    public void deleteCitizen(List<UUID> publicIds) {
        citizenCRUD.deleteCitizensByPublicIds(publicIds);
    }
}
