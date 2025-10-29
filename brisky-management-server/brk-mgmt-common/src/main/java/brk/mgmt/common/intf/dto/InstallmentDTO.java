package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.invoices.InstallmentStatusEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InstallmentDTO {
    UUID uuid;
    UUID invoiceUuid;
    BigDecimal paidAmount;
    Integer ordinal;
    InstallmentStatusEnum status;
    Date creationDate;
    String note;
}
