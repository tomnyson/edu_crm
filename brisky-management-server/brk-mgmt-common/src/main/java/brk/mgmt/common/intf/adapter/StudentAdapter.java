package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.StudentDebtDTO;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.*;
import brk.mgmt.common.intf.model.admin.AttendanceHistoryInformation;
import brk.mgmt.common.intf.model.admin.AttendanceHistorySearchCriteria;
import brk.mgmt.common.intf.model.admin.AttendanceUpdateRequest;
import brk.mgmt.common.intf.model.admin.StudentClassHistoryInformation;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.model.student.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface StudentAdapter {
    BaseSearchResponse<StudentDTO> findStudentsBy(StudentSearchCriteria criteria);

    StudentDTO findStudentByUuid(UUID studentUuid);

    StudentDTO createStudent(StudentDTO studentRequest);

    StudentDTO updateStudent(UUID uuid, StudentDTO studentRequest);

    void updateStudentStatusAndNote(UUID studentUuid, StudentStatusEnum statusEnum, String note);

    void updateStudentNote(UUID studentUuid, String note, boolean isSubNote);

    void createOrUpdateAttendance(AttendanceUpdateRequest attendanceUpdateRequest);

    BaseSearchResponse<AttendanceHistoryInformation> findAttendanceHistories(AttendanceHistorySearchCriteria criteria);

    StudentClassHistoryInformation getStudentClassHistories(UUID studentUuid);

    List<StudentDebtInformation> getAllInDebtStudents(UUID branchUUid, StudentStatusEnum debStatus);

    void addOrUpdateStudentDebt(StudentDebtDTO studentDebtDTO);

    List<StudentDisabledInformation> getAllDisabledStudents(UUID branchUuid, int month, UUID studentUuid);

    List<StudentComingDebtInformation> getAllComingDebtStudents(UUID branchUUid, int month);

    List<StudentBadDebtInformation> getAllBadDebtStudents(UUID branchUUid);

    List<StudentClassHistoryDTO> getAllLOAStudents(UUID branchUuid, UUID studentUuid, Date loaDate);

    List<StudentInvoiceInformation> findStudentInvoiceDetails(UUID studentUuid, BaseSearchCriteria baseSearchCriteria);
}
