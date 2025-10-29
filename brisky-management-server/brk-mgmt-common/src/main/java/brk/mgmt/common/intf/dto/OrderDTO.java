package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.invoices.OrderStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderDTO {
    UUID uuid;
    UUID invoiceUuid;
    UUID packageUuid;
    UUID classUuid;
    BigDecimal discountAmount;
    OrderStatusEnum status;
    PackageDTO packageDetails;
    ClassDTO classDetails;
    InvoiceDTO invoice;
    Integer registeredSessions;
}
