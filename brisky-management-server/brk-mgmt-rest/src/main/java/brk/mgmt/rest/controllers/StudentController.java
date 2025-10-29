package brk.mgmt.rest.controllers;

import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.StudentDebtDTO;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.admin.AttendanceHistoryInformation;
import brk.mgmt.common.intf.model.admin.AttendanceHistorySearchCriteria;
import brk.mgmt.common.intf.model.admin.AttendanceUpdateRequest;
import brk.mgmt.common.intf.model.admin.StudentClassHistoryInformation;
import brk.mgmt.common.intf.model.student.*;
import brk.mgmt.service.services.StudentService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/students")
@AllArgsConstructor
@RolesAllowed({PrincipalRole.ADMINISTRATOR})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentController {
    StudentService studentService;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public BaseSearchResponse<StudentDTO> findStudentsByCriteria(@NotNull StudentSearchCriteria criteria) {
        return studentService.findStudentsByCriteria(criteria);
    }

    @GetMapping("/{studentUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public StudentDTO findStudentDetails(@PathVariable("studentUuid") UUID studentUuid) {
        return studentService.findStudentDetails(studentUuid);
    }

    @GetMapping("/{studentUuid}/learningClasses")
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    @ResponseStatus(code = HttpStatus.OK)
    public List<ClassDTO> findLearningClassesOfStudent(@PathVariable("studentUuid") @NotNull UUID studentUuid,
                                                       @RequestParam(required = false) PaymentContractTypeEnum contractType) {
        return studentService.findLearningClassesOfStudent(studentUuid, contractType);
    }

    @PostMapping()
    @ResponseStatus(code = HttpStatus.OK)
    public StudentDTO createStudent(@RequestBody StudentDTO studentRequest) {
        return studentService.createStudent(studentRequest);
    }

    @PutMapping("/{studentUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public StudentDTO updateStudent(@PathVariable("studentUuid") UUID studentUuid,
                                    @RequestBody StudentDTO studentRequest) {
        return studentService.updateStudent(studentUuid, studentRequest);
    }

    @PostMapping("/{studentUuid}/schedule/disable")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public void disableStudentSchedule(@PathVariable("studentUuid") UUID studentUuid,
                                       @RequestBody StudentDisabledRequest studentDisabledRequest) {
        studentService.disableStudentSchedule(studentUuid, studentDisabledRequest);
    }

    @GetMapping("/{studentUuid}/histories")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<StudentAttendanceInformation> findStudentHistoriesBy(@PathVariable("studentUuid") UUID studentUuid,
                                                                     StudentHistorySearchCriteria searchCriteria) {
        return studentService.findStudentHistoriesBy(studentUuid, searchCriteria);
    }

    @PutMapping("/{studentUuid}/note")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public void updateStudentNote(@PathVariable("studentUuid") UUID studentUuid,
                                  @RequestBody StudentDisabledRequest studentDisabledRequest,
                                  @RequestParam(required = false, defaultValue = "true") boolean isSubNote) {
        studentService.updateStudentNote(studentUuid, studentDisabledRequest, isSubNote);
    }

    @PostMapping("/attendance")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public void updateAttendanceOfStudents(@RequestBody @NotNull AttendanceUpdateRequest attendanceUpdateRequest) {
        studentService.updateAttendanceOfStudents(attendanceUpdateRequest);
    }

    @GetMapping("/attendance/histories")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public BaseSearchResponse<AttendanceHistoryInformation> findAttendanceHistories(@NotNull AttendanceHistorySearchCriteria attendanceHistorySearchCriteria) {
        return studentService.findAttendanceHistories(attendanceHistorySearchCriteria);
    }

    @GetMapping("/{studentUuid}/classHistories")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public StudentClassHistoryInformation getStudentClassHistories(@PathVariable("studentUuid") @NotNull UUID studentUuid) {
        return studentService.getStudentClassHistories(studentUuid);
    }

    @GetMapping("/debt")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<StudentDebtInformation> getAllInDebtStudents(@RequestParam("branchUuid") UUID branchUuid,
                                                             @RequestParam(required = false) StudentStatusEnum debtStatus) {
        return studentService.getAllInDebtStudents(branchUuid, debtStatus);
    }

    @PostMapping("/debt")
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    @ResponseStatus(code = HttpStatus.OK)
    public void addBadDebt(@NotNull @RequestBody StudentDebtDTO studentDebtDTO) {
        studentService.addOrUpdateStudentDebt(studentDebtDTO);
    }

    @GetMapping("/disabled")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<StudentDisabledInformation> getAllDisabledStudents(@RequestParam("branchUuid") UUID branchUuid,
                                                                   @RequestParam("month") int month,
                                                                   @RequestParam(required = false) UUID studentUuid) {
        return studentService.getAllDisabledStudents(branchUuid, month, studentUuid);
    }

    @GetMapping("/comingDebt")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<StudentComingDebtInformation> getAllComingDebtStudents(@RequestParam("branchUuid") UUID branchUuid,
                                                                       @RequestParam("month") int month) {
        return studentService.getAllComingDebtStudents(branchUuid, month);
    }

    @GetMapping("/badDebt")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<StudentBadDebtInformation> getAllBadDebtStudents(@RequestParam("branchUuid") UUID branchUuid) {
        return studentService.getAllBadDebtStudents(branchUuid);
    }

    @GetMapping("/loa")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<StudentClassHistoryDTO> getAllLOAStudents(@RequestParam("branchUuid") UUID branchUuid,
                                                          @RequestParam(required = false) UUID studentUuid,
                                                          @RequestParam(required = false) Date loaDate) {
        return studentService.getAllLOAStudents(branchUuid, studentUuid, loaDate);
    }

    @GetMapping("/{studentUuid}/invoices")
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    @ResponseStatus(code = HttpStatus.OK)
    public List<StudentInvoiceInformation> findStudentInvoiceDetails(@PathVariable("studentUuid") @NotNull UUID studentUuid,
                                                                     @NotNull BaseSearchCriteria baseSearchCriteria) {
        return studentService.findStudentInvoiceDetails(studentUuid, baseSearchCriteria);
    }
}
