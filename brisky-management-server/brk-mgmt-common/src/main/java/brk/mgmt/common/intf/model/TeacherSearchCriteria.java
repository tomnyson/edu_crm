package brk.mgmt.common.intf.model;

import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TeacherSearchCriteria extends BaseSearchCriteria {
    UserStatusEnum status;
    UserRoleEnum role;
}
