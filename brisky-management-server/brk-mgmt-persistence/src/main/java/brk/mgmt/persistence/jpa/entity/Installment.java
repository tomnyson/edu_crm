package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.invoices.InstallmentStatusEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_installment")
public class Installment extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "invoice_uuid", nullable = false)
    UUID invoiceUuid;

    @Column(name = "paid_amount")
    BigDecimal paidAmount;

    Integer ordinal;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    InstallmentStatusEnum status;

    @Column(name = "creation_date", nullable = false)
    @Convert(converter = JPADateConverter.class)
    Date creationDate;

    String note;

    @ManyToOne
    @JoinColumn(name = "invoice_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Invoice invoice;
}
