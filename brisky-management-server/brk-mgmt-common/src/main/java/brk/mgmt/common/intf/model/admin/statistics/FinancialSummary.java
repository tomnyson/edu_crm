package brk.mgmt.common.intf.model.admin.statistics;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FinancialSummary {
    UUID classUuid;
    String className;
    List<Details> details;

    @Getter
    @Setter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Details {
        BigDecimal expectedRevenue;
        BigDecimal actualRevenue;
        int month;
    }
}
