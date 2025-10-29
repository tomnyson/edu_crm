package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.ClassAuditTrailDTO;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ClassScheduleHistorySearchCriteria;
import brk.mgmt.common.intf.model.ClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ClassTeacherHistory;
import brk.mgmt.common.intf.model.admin.ClassTimelineInformation;
import brk.mgmt.common.intf.model.admin.MakeupClassHistory;
import brk.mgmt.common.intf.model.admin.MakeupClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ScheduleWeekInformation;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface ClassAdapter {
    ClassDTO findClassByUuid(UUID classUuid);

    ClassDTO findClassByUuidIncludeInActiveSchedule(UUID classUuid);

    ClassDTO createClass(ClassDTO classDTO);

    ClassDTO updateClass(UUID classUuid, ClassDTO classDTO);

    void deleteClass(UUID classUuid);

    BaseSearchResponse<ClassDTO> findClassesBy(ClassSearchCriteria criteria);

    BaseSearchResponse<MakeupClassHistory> findMakeUpClassHistoryBy(MakeupClassSearchCriteria criteria);

    BaseSearchResponse<ClassScheduleHistoryDTO> findClassHistoriesBy(ClassScheduleHistorySearchCriteria criteria);

    List<ClassTimelineInformation> getPotentialTimelineOfStudent(UUID classUuid, UUID studentUuid, int registeredSessions, PaymentContractTypeEnum contractType);

    List<ClassTeacherHistory> getClassTeacherHistories(UUID classUuid);

    List<ScheduleWeekInformation> getScheduleWeeks(UUID classUuid, int limitWeeks);

    Date getPotentialEndDate(UUID classUuid, Date startDate, int sessionsCount);

    List<ClassAuditTrailDTO> findClassAdditionalInformation(UUID classUuid, ClassAuditTypeEnum auditType);
}
