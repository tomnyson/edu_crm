package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentMethodEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentTypeEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_invoice")
public class Invoice extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "invoice_id", unique = true, nullable = false)
    String invoiceId;

    @Column(name = "src_parent_uuid")
    UUID srcParentUuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID desBranchUuid;

    @Column(name = "student_uuid", nullable = false)
    UUID studentUuid;

    @Column(name = "origin_payment_uuid")
    UUID originPaymentUuid;

    @Column(name = "invoice_status", nullable = false)
    @Enumerated(EnumType.STRING)
    InvoiceStatusEnum status;

    @Column(name = "contract_type", nullable = false)
    @Enumerated(EnumType.STRING)
    PaymentContractTypeEnum contractType;

    @Column(name = "payment_method")
    @Enumerated(EnumType.STRING)
    PaymentMethodEnum paymentMethod;

    @Column(name = "payment_type")
    @Enumerated(EnumType.STRING)
    // unused column, consider to remove in the future
    @Deprecated(forRemoval = true)
    PaymentTypeEnum paymentType;

    String currency;

    @Column(name = "total_amount", nullable = false)
    BigDecimal totalAmount;

    @Column(name = "discount_amount")
    BigDecimal discountAmount;

    @Column(name = "paid_amount")
    BigDecimal paidAmount;

    @Column(name = "paid_date")
    @Convert(converter = JPADateConverter.class)
    Date paidDate;

    @Column(name = "creation_date", nullable = false)
    @Convert(converter = JPADateConverter.class)
    Date creationDate;

    // TODO rename column later (completion_user_uuid)
    @Column(name = "creator_uuid")
    UUID creatorUuid;

    String note;

    @Column(name = "completed_date")
    @Convert(converter = JPADateConverter.class)
    Date completedDate;

    @ManyToOne
    @JoinColumn(name = "student_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Student student;

    @ManyToOne
    @JoinColumn(name = "creator_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    User creator;

    @OneToMany(mappedBy = "invoice", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    List<Order> orders;

    @OneToMany(mappedBy = "invoice", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    List<Installment> installments;
}
