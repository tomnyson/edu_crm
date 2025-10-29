package brk.mgmt.persistence.configuration;

import brk.mgmt.persistence.jpa.entity.User;
import brk.mgmt.persistence.jpa.listener.SecurityAuditorAware;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@ComponentScan(basePackages = "brk.mgmt.persistence.adapter")
@EnableJpaAuditing(auditorAwareRef = "springSecurityAuditorAware")
@EntityScan(basePackageClasses = User.class)
@EnableJpaRepositories(basePackages = "brk.mgmt.persistence.jpa.repository")
public class PersistenceConfiguration {
    @Bean
    public AuditorAware<String> springSecurityAuditorAware() {
        return new SecurityAuditorAware();
    }
}
