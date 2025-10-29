package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HolidayDTO {
    UUID uuid;
    String name;
    Date startDate;
    Date endDate;
    List<UUID> excludedClassUuids;
    String description;
    String notification;
    HolidayStatusEnum status;
}
