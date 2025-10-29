package brk.mgmt.common.intf.model.admin.statistics;

import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseStatResponse {
    Date from;
    Date to;

    @Min(0)
    Long count;

    @Min(0)
    Long totalCount;
}
