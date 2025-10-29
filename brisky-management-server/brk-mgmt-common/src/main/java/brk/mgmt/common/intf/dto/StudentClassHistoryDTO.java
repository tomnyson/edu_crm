package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentClassHistoryDTO {
    UUID uuid;
    UUID classUuid;
    UUID studentUuid;
    String studentName;
    String className;
    UUID refUuid;
    UUID invoiceUuid;
    Integer updateQuantity;
    ScheduleUpdateTypeEnum updateType;
    StudentClassHistoryStatusEnum status;
    Date startDate;
    Date endDate;
    String note;
}
