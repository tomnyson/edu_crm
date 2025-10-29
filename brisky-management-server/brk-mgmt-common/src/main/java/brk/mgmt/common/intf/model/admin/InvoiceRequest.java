package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.dto.InstallmentDTO;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentMethodEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceRequest {
    String contractId;
    Date creationDate;
    PaymentContractTypeEnum contractType;
    UUID branchUuid;
    UUID studentUuid;
    UUID parentUuid;
    UUID creatorUuid;
    BigDecimal totalAmount;
    BigDecimal payAmount;
    BigDecimal discount;
    BigDecimal paidAmount;
    Date paidDate;
    PaymentMethodEnum paymentMethod;
    boolean saveAsDraft;
    List<OrderInformation> orders;
    List<InstallmentDTO> installments;
    List<UUID> sessionsAddedUuids;
}
