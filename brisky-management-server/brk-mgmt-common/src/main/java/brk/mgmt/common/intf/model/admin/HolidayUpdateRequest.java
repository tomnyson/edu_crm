package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HolidayUpdateRequest {
    Date startDate;
    Date endDate;
    List<UUID> excludedClassUuids;
    HolidayStatusEnum status;
}