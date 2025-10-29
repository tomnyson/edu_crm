package brk.mgmt.common.intf.model.admin.statistics;

import brk.mgmt.common.intf.dto.StudentDTO;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassStudentFinancialInformation {
    UUID studentUuid;
    StudentDTO studentValue;
    UUID activeInvoiceUuid;
    int activeSessions;
    BigDecimal sessionAmount;
}
