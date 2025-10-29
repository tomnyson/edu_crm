package brk.mgmt.common.intf.model;

import brk.mgmt.common.intf.enums.classes.ClassSearchTypeEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassScheduleHistorySearchCriteria extends BaseSearchCriteria {
    UUID classUuid;
    UUID classScheduleUuid;
    ClassSearchTypeEnum classSearchType;
    Date scheduleDate;
}
