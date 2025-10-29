package brk.mgmt.common.intf.enums.classes;

import java.util.List;

public enum ClassScheduleHistoryStatusEnum {
    ACTIVE,
    CHECKED_IN,
    ABSENCE,
    MAKE_UP_UNCOMPLETED,
    LEAVE_OF_ABSENCE,
    MAKE_UP_COMPLETED,
    ABORTED;

    public static final List<ClassScheduleHistoryStatusEnum> makeUpStates = List.of(
            MAKE_UP_UNCOMPLETED,
            MAKE_UP_COMPLETED
    );
    public static final List<ClassScheduleHistoryStatusEnum> makeUpAndAbsenceStates = List.of(
            ABSENCE,
            LEAVE_OF_ABSENCE,
            MAKE_UP_UNCOMPLETED,
            MAKE_UP_COMPLETED
    );
    public static final List<ClassScheduleHistoryStatusEnum> nonFeeStates = List.of(
            ACTIVE,
            ABSENCE,
            LEAVE_OF_ABSENCE,
            ABORTED
    );
    public static final List<ClassScheduleHistoryStatusEnum> feeStates = List.of(
            CHECKED_IN,
            MAKE_UP_UNCOMPLETED,
            MAKE_UP_COMPLETED
    );
    public static final List<ClassScheduleHistoryStatusEnum> checkedInStates = List.of(
            CHECKED_IN,
            ABSENCE,
            MAKE_UP_UNCOMPLETED,
            MAKE_UP_COMPLETED,
            LEAVE_OF_ABSENCE
    );
}
