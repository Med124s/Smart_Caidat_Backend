package net.benyghil.smartcaidatbackend.user.application;
import net.benyghil.smartcaidatbackend.shared.authentication.application.AuthenticatedUser;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.service.UserCRUD;
import net.benyghil.smartcaidatbackend.user.domain.service.UserPresence;
import net.benyghil.smartcaidatbackend.user.domain.service.UserReader;
import net.benyghil.smartcaidatbackend.user.domain.service.UserSynchronizer;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserEmail;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class UsersApplicationService {

    private final UserSynchronizer userSynchronizer;
    private final UserReader userReader;
    private final UserPresence userPresence;
    private final UserCRUD userCRUD;
    public UsersApplicationService(UserRepository userRepository,  UserCRUD userCRUD1) {
        this.userSynchronizer = new UserSynchronizer(userRepository);
        this.userReader = new UserReader(userRepository);
        this.userPresence = new UserPresence(userRepository, userReader);
        this.userCRUD = userCRUD1;
    }

    @Transactional
    public User getAuthenticatedUserWithSync(Jwt oauth2User, boolean forceResync) {
        userSynchronizer.syncWithIdp(oauth2User, forceResync);
        return userReader.getByEmail(new UserEmail(AuthenticatedUser.username().get()))
                .orElseThrow();
    }

    @Transactional(readOnly = true)
    public User getAuthenticatedUser() {
        return userReader.getByEmail(new UserEmail(AuthenticatedUser.username().get()))
                .orElseThrow();
    }

    @Transactional(readOnly = true)
    public Page<User> search(Pageable pageable, String query) {
        // Récupération des utilisateurs en base de données
        Page<User> dbUsers = userReader.search(pageable, query);

        List<User> kcUsers = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            kcUsers = userReader.searchInKeycloak(query); // recherche Keycloak
        }

        // Fusionner les utilisateurs de la BDD et Keycloak sans doublon (clé = email)
        Map<String, User> allUsersMap = new LinkedHashMap<>();

        dbUsers.getContent().forEach(user -> allUsersMap.put(user.getEmail().value(), user));
        kcUsers.forEach(user -> allUsersMap.putIfAbsent(user.getEmail().value(), user));

        List<User> mergedUsers = new ArrayList<>(allUsersMap.values());

        // Pagination manuelle après fusion
        int total = mergedUsers.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);

        // Gestion du cas où le début de page dépasse la taille totale
        if (start >= total) {
            return Page.empty(pageable);
        }

        List<User> paginatedUsers = mergedUsers.subList(start, end);
        return new PageImpl<>(paginatedUsers, pageable, total);
    }



    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(UserEmail userEmail) {
        return userReader.getByEmail(userEmail);
    }

    @Transactional
    public void updatePresence(UserPublicId userPublicId) {
        userPresence.updatePresence(userPublicId);
    }

    @Transactional(readOnly = true)
    public Optional<Instant> getLastSeen(UserPublicId userPublicId) {
        return userPresence.getLastSeenByPublicId(userPublicId);
    }

    @Transactional
    public User registerUser(User user) {
        return userCRUD.registerUser(user);
    }
    @Transactional
    //@ROLE_ADMIN
    public void updateUser(User user) {
        System.out.println("Tentative de mise à jour du user avec publicId: " + user.getUserPublicId());
        userCRUD.updateUserInKeycloakAndDb(user);
    }
    @Transactional
    public void deleteUser(List<UUID> publicIds) {
         userCRUD.deleteUsersByPublicIds(publicIds);
    }

}
