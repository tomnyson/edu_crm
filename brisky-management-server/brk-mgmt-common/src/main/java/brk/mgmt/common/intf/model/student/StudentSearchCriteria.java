package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.enums.ReferralSourceTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentSearchCriteria extends BaseSearchCriteria {
    StudentStatusEnum status;
    List<StudentStatusEnum> excludedStatuses;
    String parentName;
    String parentPhone;
    ReferralSourceTypeEnum referralSource;
    boolean compactLoad = true;
    Integer birthdayInMonth;
}
