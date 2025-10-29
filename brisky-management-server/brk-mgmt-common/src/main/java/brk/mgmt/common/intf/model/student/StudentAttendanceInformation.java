package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentAttendanceInformation {
    UUID uuid;
    UUID classScheduleUuid;
    UUID studentUuid;
    String studentName;
    Date scheduleDate;
    Date absenceDate;
    Date makeupDate;
    String description;
    ClassScheduleHistoryStatusEnum historyStatus;
    String timeSlot;
    Integer weekDay;
}
