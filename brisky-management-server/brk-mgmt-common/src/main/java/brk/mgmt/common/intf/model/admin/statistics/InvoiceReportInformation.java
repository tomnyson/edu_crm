package brk.mgmt.common.intf.model.admin.statistics;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceReportInformation {
    int month;
    int totalEndedInvoices;
    int renewQuantity;
    int terminatedQuantity;
    int inDebtQuantity;
    int badDebtQuantity;
}
