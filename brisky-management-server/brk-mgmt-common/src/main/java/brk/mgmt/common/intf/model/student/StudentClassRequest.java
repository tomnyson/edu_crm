package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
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
public class StudentClassRequest {
    List<UUID> classScheduleUuids;
    UUID studentUuid;
    Date startDate;
    int numberOfSessions;
    String note;
    StudentScheduleStatusEnum status;
    UUID loaHistoryUuid;
    Boolean reschedule;
}