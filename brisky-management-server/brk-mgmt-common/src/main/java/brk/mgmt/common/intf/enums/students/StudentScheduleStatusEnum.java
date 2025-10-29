package brk.mgmt.common.intf.enums.students;

import java.util.Arrays;
import java.util.List;

public enum StudentScheduleStatusEnum {
    STUDENT_TRIAL,
    STUDENT_LEARNING,
    STUDENT_IN_DEBT,
    STUDENT_LEAVE_OF_ABSENCE,
    STUDENT_COMPLETED,
    STUDENT_INACTIVE,
    STUDENT_SKIP_CLASS;

    public static final List<StudentScheduleStatusEnum> belongsToClass = Arrays.asList(STUDENT_TRIAL, STUDENT_LEARNING, STUDENT_IN_DEBT, STUDENT_LEAVE_OF_ABSENCE, STUDENT_COMPLETED);
}
