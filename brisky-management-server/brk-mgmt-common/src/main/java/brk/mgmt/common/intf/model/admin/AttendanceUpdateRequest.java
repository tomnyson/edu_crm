package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttendanceUpdateRequest {
    List<AttendanceUpdateData> attendanceUpdates;
    ClassScheduleHistoryStatusEnum status;
}
