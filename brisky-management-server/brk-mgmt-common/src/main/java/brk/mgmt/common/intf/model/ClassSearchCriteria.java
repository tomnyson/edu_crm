package brk.mgmt.common.intf.model;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassSearchCriteria extends BaseSearchCriteria {
    ClassStatusEnum classStatus;
    UUID teacherUuid;
    boolean includeInactiveSchedule = false;
}
