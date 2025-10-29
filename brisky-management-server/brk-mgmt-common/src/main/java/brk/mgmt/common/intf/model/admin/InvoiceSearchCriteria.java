package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceSearchCriteria extends BaseSearchCriteria {
    UUID studentUuid;
    UUID createdBy;
    PaymentContractTypeEnum contractType;
    InvoiceStatusEnum invoiceStatus;
    Date fromDate;
    Date toDate;
}
