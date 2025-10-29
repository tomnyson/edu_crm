package brk.mgmt.common.intf.enums;

import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum RevenueTypeEnum {
    REVENUE_ALL(StudentStatusEnum.values()),
    REVENUE_NEW_STUDENTS(StudentStatusEnum.STD_ACTIVE),
    REVENUE_RENEW_STUDENTS(StudentStatusEnum.STD_ACTIVE),
    REVENUE_BY_LESSONS(StudentStatusEnum.STD_ACTIVE);

    private Set<StudentStatusEnum> statusEnums;

    RevenueTypeEnum(StudentStatusEnum... statusEnums) {
        this.statusEnums = Arrays.stream(statusEnums).collect(Collectors.toUnmodifiableSet());
    }

    public Set<StudentStatusEnum> getStudentStatuses() {
        return statusEnums;
    }
}
