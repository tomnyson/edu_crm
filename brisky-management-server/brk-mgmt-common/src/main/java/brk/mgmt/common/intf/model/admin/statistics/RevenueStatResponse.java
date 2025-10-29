package brk.mgmt.common.intf.model.admin.statistics;

import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevenueStatResponse extends BaseStatResponse {
    Integer month;
    List<Statistics> statistics = new ArrayList<>();

    @AllArgsConstructor
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Statistics {
        PaymentContractTypeEnum type;
        @Min(0)
        BigDecimal totalAmount;
        @Min(0)
        BigDecimal itemsAmount;
        String currency;
    }
}
