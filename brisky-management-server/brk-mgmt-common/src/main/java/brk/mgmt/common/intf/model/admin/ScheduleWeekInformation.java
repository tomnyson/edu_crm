package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.DayOfWeek;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScheduleWeekInformation {
    UUID scheduleUuid;
    Date scheduleDate;
    String teacherName;
    String timeSlot;
    DayOfWeek dayOfWeek;
    boolean fullyCheckedIn;
    boolean notCheckedIn;
    boolean active;
}
