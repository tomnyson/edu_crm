package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.invoices.OrderStatusEnum;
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
@Table(name = "brk_order")
public class Order extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "invoice_uuid")
    UUID invoiceUuid;


    @Column(name = "package_uuid")
    UUID packageUuid;

    @Column(name = "class_uuid")
    UUID classUuid;

    @Column(name = "registered_sessions")
    Integer registeredSessions;

    @Column(name = "discount_amount")
    BigDecimal discountAmount;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    OrderStatusEnum status;

    @ManyToOne
    @JoinColumn(name = "package_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Package packageEntity;

    @ManyToOne
    @JoinColumn(name = "class_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Class classEntity;

    @ManyToOne
    @JoinColumn(name = "invoice_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Invoice invoice;
}
