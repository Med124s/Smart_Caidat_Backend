package net.benyghil.smartcaidatbackend.citizen.infrastructure.primary;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.benyghil.smartcaidatbackend.citizen.application.CitizenApplicationService;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.primary.RestCitizen;
import net.benyghil.smartcaidatbackend.wire.images.service.ImageUploaderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/citizens")
public class CitizensResource {

    private final CitizenApplicationService citizenApplicationService;
    private final ObjectMapper objectMapper;
    private final ImageUploaderService imageUploaderService;

    public CitizensResource(CitizenApplicationService citizenApplicationService,
                            ObjectMapper objectMapper,
                            ImageUploaderService imageUploaderService) {
        this.citizenApplicationService = citizenApplicationService;
        this.objectMapper = objectMapper;
        this.imageUploaderService = imageUploaderService;
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(Pageable pageable, @RequestParam String query) {
        Page<Citizen> result = citizenApplicationService.search(pageable, query);

        System.out.println("------------- SEARCH CITIZEN ----------------------");
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent().stream().map(RestSearchCitizen::from).toList());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());

        System.out.println("totaleLEMENTS:---------");
        System.out.println(result.getTotalElements());

        System.out.println("SIZE:---------");
        System.out.println(result.getContent().size());

        response.put("totalPages", result.getTotalPages());

        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RestCitizen> register(
            @RequestParam("citizen") String citizenJson,
            @RequestParam(value = "imageUrl", required = false) MultipartFile imageFile
    ) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        RestCitizen restCitizen = mapper.readValue(citizenJson, RestCitizen.class);

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = imageUploaderService.upload(imageFile, "citizens/avatars");
            restCitizen = restCitizen.withImageUrl(imagePath);
        }

        // Enregistrer citizen (mapping vers Entity, etc.)
        Citizen savedCitizen = citizenApplicationService.registerCitizen(RestCitizen.to(restCitizen));
        return ResponseEntity.ok(RestCitizen.from(savedCitizen));
    }


    @PatchMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> updateCitizen(
            @RequestParam("citizen") String userJson,
            @RequestParam(value = "imageUrl", required = false) MultipartFile imageFile
    ) {
        try {
            // 1. Désérialiser JSON → DTO
            RestCitizen dto = objectMapper.readValue(userJson, RestCitizen.class);

            // 2. Si une nouvelle image est fournie, uploader et mettre à jour l'URL dans le DTO
            if (imageFile != null && !imageFile.isEmpty()) {
                // Cette méthode est à implémenter dans un service : ImageStorageService, MinioService, etc.
                String imageUrl = imageUploaderService.upload(imageFile, "citizens/avatars" + dto.publicId()); // e.g. dossier bucket: citizens/UUID
                dto = new RestCitizen(
                        dto.publicId(),
                        dto.firstName(),
                        dto.lastName(),
                        dto.email(),
                        imageUrl, // nouvelle image
                        dto.cin(),
                        dto.idcs(),
                        dto.phone(),
                        dto.address(),
                        dto.dateBirth(),
                        dto.gender(),
                        dto.maritalStatus()
                );
            }

            // 3. Mise à jour du citoyen
            citizenApplicationService.updateCitizen(RestCitizen.to(dto));

            // 4. Réponse OK
            return ResponseEntity.ok(Map.of("message", "Citizen updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid citizen data"));
        }
    }


    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteCitizensBulk(@RequestBody List<UUID> publicIds) {
        citizenApplicationService.deleteCitizen(publicIds);
        return ResponseEntity.ok(publicIds);
    }
}
