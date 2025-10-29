package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_package")
public class Package extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID branchUuid;

    @Column(name = "package_name", nullable = false)
    String packageName;

    @Column(name = "package_type", nullable = false)
    @Enumerated(EnumType.STRING)
    PackageTypeEnum packageType;

    @Column(name = "single_price")
    BigDecimal singlePrice;

    @Column(name = "total_price")
    BigDecimal totalPrice;

    @Column(name = "quantity", nullable = false)
    Integer quantity;

    String currency;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    PackageStatusEnum status;
}
