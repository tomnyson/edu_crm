package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceDTO {
    UUID uuid;
    UUID originPaymentUuid;
    UUID studentUuid;
    UUID classUuid;
    Integer updateQuantity;
    InvoiceStatusEnum status;
    String invoiceId;
    PaymentContractTypeEnum contractType;
    BigDecimal totalAmount;
    BigDecimal discountAmount;
    BigDecimal paidAmount;
    BigDecimal itemAmount;
    Date paidDate;
    String currency;
    String studentName;
    Date creationDate;
    Date completedDate;
    StudentStatusEnum studentStatus;
    String className;
    String debtNote;
    UUID debtNoteUuid;
    String note;
    String creatorName;
}
