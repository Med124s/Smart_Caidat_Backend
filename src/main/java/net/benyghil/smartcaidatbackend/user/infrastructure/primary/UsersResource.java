package net.benyghil.smartcaidatbackend.user.infrastructure.primary;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.benyghil.smartcaidatbackend.user.application.UsersApplicationService;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.service.UserCRUD;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UsersResource {
    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private final UsersApplicationService usersApplicationService;
    private final UserCRUD userCRUD;

    public UsersResource(UsersApplicationService usersApplicationService, UserCRUD userCRUD) {
        this.usersApplicationService = usersApplicationService;
        this.userCRUD = userCRUD;
    }

    @GetMapping("/get-authenticated-user")
    public ResponseEntity<RestUser> getAuthenticatedUser(@AuthenticationPrincipal Jwt user,
                                                         @RequestParam boolean forceResync) {
        User authenticatedUser = usersApplicationService.getAuthenticatedUserWithSync(user, forceResync);

        System.out.println("******** AUTHENTICATED USER ********");
        System.out.println(authenticatedUser);
        RestUser restUser = RestUser.from(authenticatedUser);
        return ResponseEntity.ok(restUser);
    }

//    @GetMapping("/search")
//    public ResponseEntity<List<RestSearchUser>> search(Pageable pageable, @RequestParam String query) {
//        List<RestSearchUser> searchResults = usersApplicationService.search(pageable, query)
//                .stream().map(RestSearchUser::from)
//                .toList();
//        return ResponseEntity.ok(searchResults);
//    }
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(Pageable pageable, @RequestParam String query) {

        Page<User> page = usersApplicationService.search(pageable, query);
        System.out.println("------ ------");
        System.out.println(pageable);
        System.out.println("------ ------");

        List<RestSearchUser> users = page.getContent().stream()
                .map(RestSearchUser::from)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("users", users);
        response.put("currentPage", page.getNumber());
        response.put("totalItems", page.getTotalElements());
        response.put("totalPages", page.getTotalPages());

        System.out.println("------ ------");
            System.out.println(response);
        System.out.println("------ ------");

        return ResponseEntity.ok(response);
    }


    @GetMapping("/get-last-seen")
    ResponseEntity<Instant> getLastSeen(@RequestParam UUID publicId) {
        Optional<Instant> lastSeen = usersApplicationService.getLastSeen(new UserPublicId(publicId));
        if (lastSeen.isPresent()) {
            return ResponseEntity.ok(lastSeen.get());
        } else {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Unable to fetch the presence of the user " + publicId);
            return ResponseEntity.of(problemDetail).build();
        }
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> register(
        @RequestParam("user") String userJson,
        @RequestParam(value = "imageUrl", required = false) MultipartFile imageFile
) {
        Map<String, RestUser> response = new HashMap<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            RestUser restUser = mapper.readValue(userJson, RestUser.class);


            // Gérer l'image
            if (imageFile != null && !imageFile.isEmpty()) {
                // validation type/extension/taille ici (déjà vu)
                String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/" + fileName);
                Files.createDirectories(uploadPath.getParent());
                Files.write(uploadPath, imageFile.getBytes());

                restUser = new RestUser(
                        restUser.publicId(),
                        restUser.firstName(),
                        restUser.lastName(),
                        restUser.email(),
                        "/uploads/" + fileName, // nouvelle imageUrl
                        restUser.authorities(),
                        restUser.password()
                );
            }
            else {
                System.out.println("IMAGE URL IS NULL");
            }

            System.out.println("REST USER :");
            System.out.println(restUser);
            System.out.println("REST USER PASSWORD:" + restUser.password());


            User userRegister =  usersApplicationService.registerUser(RestUser.to(restUser));
            return  ResponseEntity.ok(Map.of("user", userRegister));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "User registration failed: " + e.getMessage()));
        }

    }

    @PatchMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> updateUser(
            @RequestParam("user") String userJson,
            @RequestParam(value = "imageUrl", required = false) MultipartFile imageFile
    ) {
        Map<String, String> response = new HashMap<>();

        try {
            ObjectMapper mapper = new ObjectMapper();
            RestUser restUser = mapper.readValue(userJson, RestUser.class);
            System.out.println("******************* on REST :");
//            System.out.println(restUser.password());
            // Préparer le builder
            RestUserBuilder builder = RestUserBuilder.restUser()
                    .publicId(restUser.publicId())
                    .firstName(restUser.firstName())
                    .lastName(restUser.lastName())
                    .email(restUser.email())
                    .authorities(restUser.authorities());
                    //.password(restUser.password());

            // Ajouter authorities si non null
            if (restUser.authorities() != null) {
                System.out.println("AUTHORITIES:" + restUser.authorities());
                builder.authorities(restUser.authorities());
            } else {
                System.out.println("AUTHORITIES IS NULL   :");
                builder.authorities(Set.of()); // ou garder la valeur actuelle dans la DB
            }

            // Ajouter l'image si fournie
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/" + fileName);
                Files.createDirectories(uploadPath.getParent());
                Files.write(uploadPath, imageFile.getBytes());

                builder.imageUrl("/uploads/" + fileName);
            } else {
                builder.imageUrl(restUser.imageUrl()); // garder l’ancienne image
            }

            RestUser updatedUser = builder.build();
            usersApplicationService.updateUser(RestUser.to(updatedUser));
            response.put("message", "User updated successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("message", "User update failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

    }
    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteUsersBulk(@RequestBody List<UUID> publicIds) {
        System.out.println("************ DELETE USER ******************");
        System.out.println(publicIds);
        usersApplicationService.deleteUser(publicIds);
        return ResponseEntity.ok(publicIds);
    }

}


