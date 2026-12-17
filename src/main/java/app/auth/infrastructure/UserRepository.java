package app.auth.infrastructure;

import app.auth.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Port de persistance du module Auth implémenté par Spring Data. */
public interface UserRepository extends JpaRepository<UserEntity,Long> {
    boolean existsByEmail(String email); Optional<UserEntity> findEntityByEmail(String email);
    default Optional<UserAccount> findByEmail(String email){return findEntityByEmail(email).map(UserEntity::toDomain);}
    default UserAccount save(UserAccount account){return save(new UserEntity(account)).toDomain();}
}
