package brk.mgmt;

import brk.mgmt.persistence.configuration.PersistenceConfiguration;
import brk.mgmt.rest.configuration.RestConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({RestConfiguration.class, PersistenceConfiguration.class})
public class BriskyManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(BriskyManagementApplication.class, args);
    }
}
