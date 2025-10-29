package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttendanceHistorySearchCriteria extends BaseSearchCriteria {
    UUID studentUuid;
    UUID teacherUuid;
    UUID classUuid;
    ClassScheduleHistoryStatusEnum status;
    Date from;
    Date to;
}
