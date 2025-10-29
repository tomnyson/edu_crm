package brk.mgmt.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_branch")
public class Branch extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_id", unique = true, nullable = false)
    String branchId;

    @Column(name = "branch_name", nullable = false)
    String branchName;

    @Column(name = "country_code", nullable = false)
    String countryCode;

    @Column(name = "zip_code", nullable = false)
    Integer zipCode;

    @Column(name = "state", nullable = false)
    String state;

    @Column(name = "city", nullable = false)
    String city;

    @Column(name = "address_1")
    String address1;

    @Column(name = "address_2")
    String address2;

    @Column(name = "address_3")
    String address3;
}
