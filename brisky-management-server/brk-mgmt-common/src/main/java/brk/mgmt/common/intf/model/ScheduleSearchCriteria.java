package brk.mgmt.common.intf.model;

import brk.mgmt.common.intf.enums.classes.ClassTypeEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.time.DayOfWeek;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScheduleSearchCriteria {
    UUID branchUuid;
    UUID teacherUuid;
    UUID classUuid;
    UUID classroomUuid;
    UUID courseUuid;
    Date from;
    Date to;
    String startTime;
    String endTime;
    DayOfWeek weekDay;
    ClassTypeEnum classType;
}
