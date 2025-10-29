package brk.mgmt.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_store")
public class Store extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "package_uuid", nullable = false)
    UUID packageUuid;

    @Column(name = "stock_quantity")
    Integer stockQuantity;

    @OneToOne
    @JoinColumn(name = "package_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Package packageEntity;

    @OneToMany(mappedBy = "store")
    List<StoreHistory> histories;
}
