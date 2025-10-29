package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassScheduleHistoryDTO {
    UUID uuid;
    UUID classScheduleUuid;
    UUID studentScheduleUuid;
    UUID studentUuid;
    UUID originHistoryUuid;
    String studentName;
    UserDTO parent;
    Date scheduleDate;
    Date absenceDate;
    Date makeupDate;
    String description;
    ClassScheduleHistoryStatusEnum historyStatus;
    Boolean isClassScheduleActive = Boolean.TRUE;
}
