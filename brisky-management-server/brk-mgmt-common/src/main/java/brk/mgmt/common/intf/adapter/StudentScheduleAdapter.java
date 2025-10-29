package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.model.student.StudentAttendanceInformation;
import brk.mgmt.common.intf.model.student.StudentClassRequest;
import brk.mgmt.common.intf.model.student.StudentDisabledRequest;
import brk.mgmt.common.intf.model.student.StudentHistorySearchCriteria;
import brk.mgmt.common.intf.model.student.StudentLOARequest;
import brk.mgmt.common.intf.model.student.StudentScheduleSearchRequest;
import brk.mgmt.common.intf.model.student.StudentSessionRequest;
import brk.mgmt.common.intf.model.student.StudentTransferRequest;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface StudentScheduleAdapter {
    List<StudentScheduleDTO> findStudentsByClassUuid(UUID classUuid);

    List<StudentScheduleDTO> findStudentsByClassScheduleUuids(StudentScheduleSearchRequest studentScheduleSearchRequest);

    void addOrUpdateStudentSchedule(UUID classUuid, StudentClassRequest studentClassRequest, boolean isPaymentContract);

    void addStudentSchedule(UUID classUuid, StudentClassRequest studentClassRequest,
                            ScheduleUpdateTypeEnum scheduleUpdateType);

    void deleteStudentSchedule(UUID classUuid, UUID studentUuid);

    void updateStudentScheduleSessions(UUID classUuid, UUID studentUuid,
                                       StudentSessionRequest studentSessionRequest, boolean isManuallyUpdate);

    void transferStudentSchedule(UUID classUuid, UUID studentUuid,
                                 StudentTransferRequest studentTransferRequest);

    void updateStudentLeaveOfAbsence(UUID classUuid, UUID studentUuid,
                                     StudentLOARequest studentLOARequest);

    StudentDTO disableStudentSchedule(UUID studentUuid, StudentDisabledRequest studentDisabledRequest);

    List<StudentAttendanceInformation> findAllStudentHistoriesInClass(UUID studentUuid, StudentHistorySearchCriteria searchCriteria);

    List<ClassDTO> findLearningClassesByStudentUuidAndContractType(UUID studentUuid, PaymentContractTypeEnum contractType);

    List<StudentScheduleDTO> getAllActiveSchedule(Date scheduleDate);
}
