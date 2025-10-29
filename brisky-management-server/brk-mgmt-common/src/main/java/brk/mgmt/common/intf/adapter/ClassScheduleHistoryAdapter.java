package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.model.admin.MakeUpClassRequest;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ClassScheduleHistoryAdapter {
    void createClassHistoriesAsync(UUID classScheduleUuid, StudentScheduleDTO studentScheduleDTO);

    void createClassHistoriesAsync(UUID classScheduleUuid, StudentScheduleDTO studentScheduleDTO, int numberOfWeeks);

    void createNewClassHistory(UUID classScheduleUuid, StudentScheduleDTO schedule, UUID historyUuid, Date scheduleDate);

    CompletableFuture<List<UUID>> updateClassHistoriesAsync(boolean includePastDates);

    void removeClassHistoriesAsync(UUID classScheduleUuid, UUID studentUuid, Date fromDate);

    void updateStudentMakeUpClass(UUID historyUuid, MakeUpClassRequest makeUpClassRequest);

    void updateStudentMakeUpNote(UUID historyUuid, MakeUpClassRequest makeUpClassRequest);

    void revertStudentMakeUpClass(UUID historyUuid);

    boolean isClassScheduleExpiring(UUID studentUuid, UUID classScheduleUuid, Date scheduleDate);

    ClassScheduleHistoryDTO findLastScheduleHistory(UUID studentUuid, UUID classScheduleUuid);
}
