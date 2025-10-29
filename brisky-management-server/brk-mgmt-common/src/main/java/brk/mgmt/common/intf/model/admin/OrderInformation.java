package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.ClassDTO;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderInformation {
    UUID invoiceUuid;
    UUID packageUuid;
    UUID classUuid;
    BigDecimal discount;
    BigDecimal totalAmount;
    BigDecimal payAmount;
    PackageDTO packageValue;
    ClassDTO classValue;
    Date startDate;
    Date endDate;
    Integer registeredSessions;
}
