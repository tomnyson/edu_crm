package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MakeupClassHistory {
    UUID uuid;
    UUID classScheduleUuid;
    String className;
    UUID studentUuid;
    String studentName;
    ClassScheduleHistoryStatusEnum historyStatus;
    Date absenceDate;
    Date makeupDate;
    String teacherName;
    String note;
}
