package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.invoices.PackageStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PackageDTO {
    UUID uuid;
    UUID branchUuid;
    PackageTypeEnum packageType;
    BigDecimal singlePrice;
    BigDecimal totalPrice;
    Integer quantity;
    String currency;
    String packageName;
    PackageStatusEnum status;
}
