package brk.mgmt.common.intf.model.admin.statistics;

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
public class ActualClassStudentRevenueInformation {
    UUID studentUuid;
    String studentName;
    int consumedSessions;
    int remainingSessions;
    int debtSessions;
    BigDecimal singlePrice;
    BigDecimal revenue;
}
