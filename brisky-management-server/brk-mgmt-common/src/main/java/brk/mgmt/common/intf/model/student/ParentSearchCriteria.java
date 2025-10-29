package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParentSearchCriteria extends BaseSearchCriteria {
    UserStatusEnum status;
    List<UserStatusEnum> excludedStatuses;
    String parentPhone;
}
