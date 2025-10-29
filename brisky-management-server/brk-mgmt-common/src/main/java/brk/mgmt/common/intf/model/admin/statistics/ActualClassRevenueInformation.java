package brk.mgmt.common.intf.model.admin.statistics;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActualClassRevenueInformation {
    UUID classUuid;
    String className;
    List<Revenue> revenue;
    List<ActualClassStudentRevenueInformation> classStudentRevenue;

    @Getter
    @Setter
    @Builder
    public static class Revenue {
        Date from;
        Date to;
        BigDecimal amount;
    }
}
