package net.benyghil.smartcaidatbackend.user.infrastructure.secondary.repository;


import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserEmail;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.AuthorityEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SpringDataUserRepository implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    public SpringDataUserRepository(JpaUserRepository jpaUserRepository ) {
        this.jpaUserRepository = jpaUserRepository;
    }

//    @Override
//    public User save(User user) {
//
//        if (user.getDbId() != null) {
//            Optional<UserEntity> userToUpdateOpt = jpaUserRepository.findById(user.getDbId());
//            if (userToUpdateOpt.isPresent()) {
//
//                UserEntity userToUpdate = userToUpdateOpt.get();
//                userToUpdate.updateFromUser(user);
//                jpaUserRepository.saveAndFlush(userToUpdate);
//            }
//        } else {
//            jpaUserRepository.save(UserEntity.from(user));
//        }
//    }

@Override
public void save(User user) {

    System.out.println("SAVING USER DATA USER REPOSITORY*******************");

    if (user.getDbId() != null) {
        Optional<UserEntity> userToUpdateOpt = jpaUserRepository.findById(user.getDbId());
        if (userToUpdateOpt.isPresent()) {
            UserEntity userToUpdate = userToUpdateOpt.get();
            userToUpdate.updateFromUser(user);
            jpaUserRepository.saveAndFlush(userToUpdate);
//            UserEntity updated = jpaUserRepository.saveAndFlush(userToUpdate);
//             UserEntity.toDomain(updated);
        }
    }
        jpaUserRepository.save(UserEntity.from(user));
//    UserEntity saved = jpaUserRepository.save(UserEntity.from(user));
//     UserEntity.toDomain(saved);
}



    @Override
    public Optional<User> getOneByEmail(UserEmail userEmail) {
        return jpaUserRepository.findByEmail(userEmail.value())
                .map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> getOneByIdcs(UserEmail userEmail) {
        return Optional.empty();
    }

    @Override
    public List<User> getByPublicIds(Set<UserPublicId> userPublicIds) {
        List<UUID> rawPublicIds = userPublicIds.stream().map(UserPublicId::value).toList();
        return jpaUserRepository.findByPublicIdIn(rawPublicIds)
                .stream()
                .map(UserEntity::toDomain)
                .toList();
    }

    @Override
    public Page<User> search(Pageable pageable, String query) {
        return jpaUserRepository.search(pageable, query).map(UserEntity::toDomain);
    }



    @Override
    public int updateLastSeenByPublicId(UserPublicId userPublicId, Instant lastSeen) {
        return jpaUserRepository.updateLastSeen(userPublicId.value(), lastSeen);
    }

    @Override
    public Optional<User> getOneByPublicId(UserPublicId userPublicId) {
        return jpaUserRepository.findOneByPublicId(userPublicId.value())
                .map(UserEntity::toDomain);
    }

    @Override
    public void delete(User user) {
        jpaUserRepository.delete(UserEntity.from(user));
    }
}
