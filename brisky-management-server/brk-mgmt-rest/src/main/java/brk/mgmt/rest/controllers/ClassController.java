package brk.mgmt.rest.controllers;

import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ClassScheduleHistorySearchCriteria;
import brk.mgmt.common.intf.model.ClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.*;
import brk.mgmt.common.intf.model.student.*;
import brk.mgmt.service.services.ClassService;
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
@RequestMapping("/v1/classes")
@AllArgsConstructor
@RolesAllowed({PrincipalRole.ADMINISTRATOR})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClassController {
    ClassService classService;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public BaseSearchResponse<ClassInformation> findClassesByCriteria(@NotNull ClassSearchCriteria criteria) {
        return classService.findClassesByCriteria(criteria);
    }

    @GetMapping("/{classUuid}/potentialTimeline")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<ClassTimelineInformation> getPotentialTimelineOfStudent(@PathVariable("classUuid") @NotNull UUID classUuid,
                                                                        @RequestParam UUID studentUuid,
                                                                        @RequestParam int registeredSessions,
                                                                        @RequestParam PaymentContractTypeEnum contractType) {
        return classService.getPotentialTimelineOfStudent(classUuid, studentUuid, registeredSessions, contractType);
    }

    @GetMapping("/{classUuid}/scheduleWeeks")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<ScheduleWeekInformation> getScheduleWeeks(@PathVariable("classUuid") @NotNull UUID classUuid,
                                                          @RequestParam("limit") int limitWeeks) {
        return classService.getScheduleWeeks(classUuid, limitWeeks);
    }

    @GetMapping("/{classUuid}/classTeacherHistories")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<ClassTeacherHistory> getClassTeacherHistories(@PathVariable("classUuid") @NotNull UUID classUuid) {
        return classService.getClassTeacherHistories(classUuid);
    }

    @GetMapping("/{classUuid}/potentialEndDate")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public Date getPotentialEndDate(@PathVariable("classUuid") @NotNull UUID classUuid,
                                    @RequestParam Date startDate,
                                    @RequestParam int sessionsCount) {
        return classService.getPotentialEndDate(classUuid, startDate, sessionsCount);
    }

    @GetMapping("/{classUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public ClassInformation findClassByUuid(@PathVariable("classUuid") @NotNull UUID classUuid,
                                            @RequestParam(required = false, defaultValue = "false") boolean includeInactiveSchedule) {
        return classService.findClassByUuid(classUuid, includeInactiveSchedule);
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.OK)
    public ClassDTO createClass(@RequestBody @NotNull ClassDTO classDTO) {
        return classService.createClass(classDTO);
    }

    @PutMapping("/{classUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public ClassDTO updateClass(@PathVariable("classUuid") @NotNull UUID classUuid,
                                @RequestBody @NotNull ClassDTO classDTO) {
        return classService.updateClass(classUuid, classDTO);
    }

    @DeleteMapping("/{classUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    public void deleteClassByUuid(@PathVariable("classUuid") @NotNull UUID classUuid) {
        classService.deleteClass(classUuid);
    }

    @PostMapping("/schedule/students")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public List<StudentScheduleDTO> getStudentList(@RequestBody @NotNull StudentScheduleSearchRequest studentScheduleSearchRequest) {
        return classService.getStudentList(studentScheduleSearchRequest);
    }

    @PostMapping("/{classUuid}/schedule/students")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public ClassDTO addStudentToClass(@PathVariable("classUuid") @NotNull UUID classUuid,
                                      @RequestBody @NotNull StudentClassRequest studentClassRequest) {
        return classService.addStudentToClass(classUuid, studentClassRequest);
    }

    @DeleteMapping("/{classUuid}/schedule/students/{studentUuid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public ClassDTO removeStudentFromClass(@PathVariable("classUuid") @NotNull UUID classUuid,
                                           @PathVariable("studentUuid") @NotNull UUID studentUuid) {
        return classService.removeStudentFromClass(classUuid, studentUuid);
    }

    @PutMapping("/{classUuid}/schedule/students/{studentUuid}/sessions")
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    @ResponseStatus(code = HttpStatus.OK)
    public ClassDTO updateStudentSessionInClass(@PathVariable("classUuid") @NotNull UUID classUuid,
                                                @PathVariable("studentUuid") @NotNull UUID studentUuid,
                                                @RequestBody @NotNull StudentSessionRequest studentSessionRequest) {
        return classService.updateStudentSessionInClass(classUuid, studentUuid, studentSessionRequest);
    }

    @PutMapping("/{classUuid}/schedule/students/{studentUuid}/transfer")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public ClassDTO transferStudentFromClass(@PathVariable("classUuid") @NotNull UUID classUuid,
                                             @PathVariable("studentUuid") @NotNull UUID studentUuid,
                                             @RequestBody @NotNull StudentTransferRequest studentTransferRequest) {
        return classService.transferStudentFromClass(classUuid, studentUuid, studentTransferRequest);
    }

    @PostMapping("/{classUuid}/schedule/students/{studentUuid}/loa")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public ClassDTO submitStudentLeaveOfAbsence(@PathVariable("classUuid") @NotNull UUID classUuid,
                                                @PathVariable("studentUuid") @NotNull UUID studentUuid,
                                                @RequestBody @NotNull StudentLOARequest studentLOARequest) {
        return classService.submitStudentLeaveOfAbsence(classUuid, studentUuid, studentLOARequest);
    }

    @GetMapping("/makeup")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public BaseSearchResponse<MakeupClassHistory> findMakeUpClassHistoryByCriteria(@NotNull MakeupClassSearchCriteria criteria) {
        return classService.findMakeUpClassHistoryByCriteria(criteria);
    }

    @GetMapping("/histories")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public BaseSearchResponse<ClassScheduleHistoryDTO> findClassHistoriesByCriteria(@NotNull ClassScheduleHistorySearchCriteria criteria) {
        return classService.findClassHistoriesByCriteria(criteria);
    }

    @PostMapping("/histories/{historyUuid}/makeup")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public void updateStudentMakeUpClass(@PathVariable("historyUuid") @NotNull UUID historyUuid,
                                         @RequestBody @NotNull MakeUpClassRequest makeUpClassRequest) {
        classService.updateStudentMakeUpClass(historyUuid, makeUpClassRequest);
    }

    @PostMapping("/histories/{historyUuid}/makeup/note")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public void updateStudentMakeUpNote(@PathVariable("historyUuid") @NotNull UUID historyUuid,
                                        @RequestBody @NotNull MakeUpClassRequest makeUpClassRequest) {
        classService.updateStudentMakeUpNote(historyUuid, makeUpClassRequest);
    }

    @PostMapping("/histories/{historyUuid}/makeup/revert")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
            PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
    public void revertStudentMakeUpClass(@PathVariable("historyUuid") @NotNull UUID historyUuid) {
        classService.revertStudentMakeUpClass(historyUuid);
    }
}
