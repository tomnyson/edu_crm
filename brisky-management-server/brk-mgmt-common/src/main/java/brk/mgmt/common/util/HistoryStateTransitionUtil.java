package brk.mgmt.common.util;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import lombok.experimental.UtilityClass;

@UtilityClass
public class HistoryStateTransitionUtil {
    public boolean isClassHistoryReverted(ClassScheduleHistoryStatusEnum from, ClassScheduleHistoryStatusEnum to) {
        return ClassScheduleHistoryStatusEnum.feeStates.contains(from) &&
                ClassScheduleHistoryStatusEnum.nonFeeStates.contains(to);
    }

    public boolean isClassHistoryConsumed(ClassScheduleHistoryStatusEnum from, ClassScheduleHistoryStatusEnum to) {
        return ClassScheduleHistoryStatusEnum.nonFeeStates.contains(from) &&
                ClassScheduleHistoryStatusEnum.feeStates.contains(to);
    }
}
