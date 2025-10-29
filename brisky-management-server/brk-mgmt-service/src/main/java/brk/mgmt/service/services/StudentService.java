package brk.mgmt.service.services;

import brk.mgmt.common.intf.adapter.StudentAdapter;
import brk.mgmt.common.intf.adapter.StudentScheduleAdapter;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.StudentDebtDTO;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.*;
import brk.mgmt.common.intf.model.admin.AttendanceHistoryInformation;
import brk.mgmt.common.intf.model.admin.AttendanceHistorySearchCriteria;
import brk.mgmt.common.intf.model.admin.AttendanceUpdateRequest;
import brk.mgmt.common.intf.model.admin.StudentClassHistoryInformation;
import brk.mgmt.common.intf.model.student.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentService {
    StudentAdapter studentAdapter;
    StudentScheduleAdapter studentScheduleAdapter;

    public BaseSearchResponse<StudentDTO> findStudentsByCriteria(StudentSearchCriteria criteria) {
        return studentAdapter.findStudentsBy(criteria);
    }

    public StudentDTO findStudentDetails(UUID studentUuid) {
        return studentAdapter.findStudentByUuid(studentUuid);
    }

    public StudentDTO createStudent(StudentDTO studentRequest) {
        return studentAdapter.createStudent(studentRequest);
    }

    public StudentDTO updateStudent(UUID studentUuid, StudentDTO studentRequest) {
        if (studentRequest.getStatus() == StudentStatusEnum.STD_INACTIVE) {
            // Disable all current valid classes
            return studentScheduleAdapter.disableStudentSchedule(studentUuid, new StudentDisabledRequest());
        } else {
            return studentAdapter.updateStudent(studentUuid, studentRequest);
        }
    }

    public void disableStudentSchedule(UUID studentUuid, StudentDisabledRequest studentDisabledRequest) {
        studentScheduleAdapter.disableStudentSchedule(studentUuid, studentDisabledRequest);
    }

    public List<StudentAttendanceInformation> findStudentHistoriesBy(UUID studentUuid, StudentHistorySearchCriteria searchCriteria) {
        return studentScheduleAdapter.findAllStudentHistoriesInClass(studentUuid, searchCriteria);
    }

    public List<ClassDTO> findLearningClassesOfStudent(UUID studentUuid,
                                                       PaymentContractTypeEnum contractType) {
        return studentScheduleAdapter.findLearningClassesByStudentUuidAndContractType(studentUuid, contractType);
    }

    public void updateStudentNote(UUID studentUuid, StudentDisabledRequest studentDisabledRequest, boolean isSubNote) {
        studentAdapter.updateStudentNote(studentUuid, studentDisabledRequest.getNote(), isSubNote);
    }

    public void updateAttendanceOfStudents(AttendanceUpdateRequest attendanceUpdateRequest) {
        studentAdapter.createOrUpdateAttendance(attendanceUpdateRequest);
    }

    public BaseSearchResponse<AttendanceHistoryInformation> findAttendanceHistories(AttendanceHistorySearchCriteria attendanceHistorySearchCriteria) {
        return studentAdapter.findAttendanceHistories(attendanceHistorySearchCriteria);
    }

    public StudentClassHistoryInformation getStudentClassHistories(UUID studentUuid) {
        return studentAdapter.getStudentClassHistories(studentUuid);
    }

    public List<StudentDebtInformation> getAllInDebtStudents(UUID branchUUid, StudentStatusEnum debStatus) {
        return studentAdapter.getAllInDebtStudents(branchUUid, debStatus);
    }

    public void addOrUpdateStudentDebt(StudentDebtDTO studentDebtDTO) {
        studentAdapter.addOrUpdateStudentDebt(studentDebtDTO);
    }

    public List<StudentDisabledInformation> getAllDisabledStudents(UUID branchUuid, int month, UUID studentUuid) {
        return studentAdapter.getAllDisabledStudents(branchUuid, month, studentUuid);
    }

    public List<StudentComingDebtInformation> getAllComingDebtStudents(UUID branchUuid, int month) {
        return studentAdapter.getAllComingDebtStudents(branchUuid, month);
    }

    public List<StudentBadDebtInformation> getAllBadDebtStudents(UUID branchUUid) {
        return studentAdapter.getAllBadDebtStudents(branchUUid);
    }

    public List<StudentClassHistoryDTO> getAllLOAStudents(UUID branchUuid,
                                                          UUID studentUuid,
                                                          Date loaDate) {
        return studentAdapter.getAllLOAStudents(branchUuid, studentUuid, loaDate);
    }

    public List<StudentInvoiceInformation> findStudentInvoiceDetails(UUID studentUuid,
                                                                     BaseSearchCriteria baseSearchCriteria) {
        return studentAdapter.findStudentInvoiceDetails(studentUuid, baseSearchCriteria);
    }
}
