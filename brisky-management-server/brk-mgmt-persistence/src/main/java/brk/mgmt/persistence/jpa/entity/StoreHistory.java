package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.Date;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_store_history")
public class StoreHistory extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "store_uuid", nullable = false)
    UUID storeUuid;

    @Column(name = "branch_uuid")
    UUID branchUuid;

    @Column(name = "added_date", nullable = false)
    @Convert(converter = JPADateConverter.class)
    Date addedDate;

    @Column(name = "received_user_uuid")
    UUID receivedUserUuid;

    @Column(name = "added_quantity")
    Integer addQuantity;

    @Column(name = "package_name")
    String packageName;

    @ManyToOne
    @JoinColumn(name = "store_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Store store;

    @ManyToOne
    @JoinColumn(name = "received_user_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    User user;
}
