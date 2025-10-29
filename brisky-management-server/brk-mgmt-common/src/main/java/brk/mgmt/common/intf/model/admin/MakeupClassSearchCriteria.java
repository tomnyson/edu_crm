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
public class MakeupClassSearchCriteria extends BaseSearchCriteria {
    ClassScheduleHistoryStatusEnum historyStatus;
    Date from;
    Date to;
    UUID studentUuid;
}
