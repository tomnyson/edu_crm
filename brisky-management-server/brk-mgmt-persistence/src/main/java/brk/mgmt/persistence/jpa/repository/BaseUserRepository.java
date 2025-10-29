package brk.mgmt.persistence.jpa.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

@NoRepositoryBean
public interface BaseUserRepository<Entity, Key> extends CrudRepository<Entity, Key> {
    Optional<Entity> findByUsernameOrEmail(String username, String email);

    Optional<Entity> findFirstByCountryCodeAndMobile(String countryCode, String mobile);

    Entity findFirstByMobileAndUsername(String mobile, String username);
}
