package brk.mgmt.service.services;

import brk.mgmt.common.intf.adapter.AdminAdapter;
import brk.mgmt.common.intf.adapter.ClassAdapter;
import brk.mgmt.common.intf.adapter.ClassScheduleHistoryAdapter;
import brk.mgmt.common.intf.adapter.StudentScheduleAdapter;
import brk.mgmt.common.intf.dto.ClassAuditTrailDTO;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.ClassScheduleHistorySearchCriteria;
import brk.mgmt.common.intf.model.ClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ClassInformation;
import brk.mgmt.common.intf.model.admin.ClassProcessInformation;
import brk.mgmt.common.intf.model.admin.ClassTeacherHistory;
import brk.mgmt.common.intf.model.admin.ClassTimelineInformation;
import brk.mgmt.common.intf.model.admin.CurriculumInformation;
import brk.mgmt.common.intf.model.admin.MakeUpClassRequest;
import brk.mgmt.common.intf.model.admin.MakeupClassHistory;
import brk.mgmt.common.intf.model.admin.MakeupClassSearchCriteria;
import brk.mgmt.common.intf.model.admin.ScheduleWeekInformation;
import brk.mgmt.common.intf.model.student.StudentClassRequest;
import brk.mgmt.common.intf.model.student.StudentLOARequest;
import brk.mgmt.common.intf.model.student.StudentScheduleSearchRequest;
import brk.mgmt.common.intf.model.student.StudentSessionRequest;
import brk.mgmt.common.intf.model.student.StudentTransferRequest;
import brk.mgmt.common.util.CommonUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.security.AppSecurityContext;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClassService {
    ClassAdapter classAdapter;
    StudentScheduleAdapter studentScheduleAdapter;
    ClassScheduleHistoryAdapter classScheduleHistoryAdapter;

    AdminAdapter adminAdapter;

    public ClassInformation findClassByUuid(UUID classUuid, boolean includeInactiveSchedule) {
        ClassDTO classDTO = includeInactiveSchedule ? classAdapter.findClassByUuidIncludeInActiveSchedule(classUuid)
                : classAdapter.findClassByUuid(classUuid);
        this.checkValidityOfAuthUser(classDTO);

        List<StudentScheduleDTO> activeStudents = getActiveStudentsInClass(classDTO.getUuid());
        Map<StudentScheduleStatusEnum, Long> studentCount = activeStudents.stream()
                .collect(Collectors.groupingBy(
                        StudentScheduleDTO::getStatus,
                        Collectors.counting()
                ));
        return ClassInformation.builder()
                .classDetails(classDTO)
                .totalStudents((long) activeStudents.size())
                .trialStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_TRIAL))
                .learningStudents(Optional.ofNullable(studentCount.get(StudentScheduleStatusEnum.STUDENT_LEARNING)).orElse(0L)
                        + Optional.ofNullable(studentCount.get(StudentScheduleStatusEnum.STUDENT_COMPLETED)).orElse(0L))
                .inDebtStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_IN_DEBT))
                .loaStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE))
                .build();
    }

    public ClassDTO createClass(ClassDTO classDTO) {
        return classAdapter.createClass(classDTO);
    }

    public ClassDTO updateClass(UUID classUuid, ClassDTO classDTO) {
        this.checkValidityOfAuthUser(classDTO);
        ClassDTO updatedClass = classAdapter.updateClass(classUuid, classDTO);
        List<UUID> studentUuids =
                studentScheduleAdapter.findStudentsByClassUuid(classUuid).stream()
                        .map(StudentScheduleDTO::getStudentUuid)
                        .distinct()
                        .toList();
        adminAdapter.recalculateEndDateAsync(studentUuids);
        return updatedClass;
    }

    public void deleteClass(UUID classUuid) {
        this.checkValidityOfAuthUser(classAdapter.findClassByUuid(classUuid));
        classAdapter.deleteClass(classUuid);
    }

    /**
     * To validate if user has rights to do actions on specific class
     *
     * @param classDTO
     */
    private void checkValidityOfAuthUser(ClassDTO classDTO) {
        List<UUID> teacherUuidsBelongToClass = classDTO.getSchedule().stream()
                .flatMap(cs -> Stream.of(cs.getTeacherUuid(), cs.getForeignTeacherUuid(),
                        cs.getTeachingAssistantUuid(), cs.getReviewerUuid()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())
                && !teacherUuidsBelongToClass.contains(AppSecurityContext.getUserUuid())) {
            throw new BusinessException("User does not have right permission to check the class!");
        }
    }

    public BaseSearchResponse<ClassInformation> findClassesByCriteria(ClassSearchCriteria criteria) {
        BaseSearchResponse<ClassDTO> classesResponse = classAdapter.findClassesBy(criteria);
        List<ClassInformation> classInformationList = new ArrayList<>();
        classesResponse.getResults().forEach(classDTO -> {
            // get class process/curriculum
            List<ClassAuditTrailDTO> curriculums = classAdapter.findClassAdditionalInformation(classDTO.getUuid(),
                    ClassAuditTypeEnum.CURRICULUM_ADD);
            List<ClassAuditTrailDTO> classProcesses = classAdapter.findClassAdditionalInformation(classDTO.getUuid(),
                    ClassAuditTypeEnum.CLASS_PROCESS_ADD);
            // get active student stats
            List<StudentScheduleDTO> activeStudents = getActiveStudentsInClass(classDTO.getUuid());
            Map<StudentScheduleStatusEnum, Long> studentCount = activeStudents.stream()
                    .collect(Collectors.groupingBy(
                            StudentScheduleDTO::getStatus,
                            Collectors.counting()
                    ));
            classInformationList.add(ClassInformation.builder()
                    .classDetails(classDTO)
                    .totalStudents((long) activeStudents.size())
                    .trialStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_TRIAL))
                    .learningStudents(Optional.ofNullable(studentCount.get(StudentScheduleStatusEnum.STUDENT_LEARNING)).orElse(0L)
                            + Optional.ofNullable(studentCount.get(StudentScheduleStatusEnum.STUDENT_COMPLETED)).orElse(0L))
                    .inDebtStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_IN_DEBT))
                    .loaStudents(studentCount.get(StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE))
                    .curriculums(curriculums.stream()
                            .map(audit -> CurriculumInformation.builder()
                                    .curriculumUuid(audit.getObjectUuid())
                                    .curriculumName(audit.getObjectId())
                                    .curriculumStartDate(audit.getFromDate())
                                    .build())
                            .toList())
                    .classProcesses(classProcesses.stream()
                            .map(audit -> ClassProcessInformation.builder()
                                    .classProcessId(audit.getObjectId())
                                    .classProcessStartDate(audit.getFromDate())
                                    .build())
                            .toList())
                    .build());
        });
        return BaseSearchResponse.<ClassInformation>builder()
                .total(classesResponse.getTotal())
                .currentPage(classesResponse.getCurrentPage())
                .results(classInformationList)
                .build();
    }

    public List<ClassTimelineInformation> getPotentialTimelineOfStudent(UUID classUuid,
                                                                        UUID studentUuid,
                                                                        int registeredSessions,
                                                                        PaymentContractTypeEnum contractType) {
        return classAdapter.getPotentialTimelineOfStudent(classUuid, studentUuid, registeredSessions, contractType);
    }

    public List<ClassTeacherHistory> getClassTeacherHistories(UUID classUuid) {
        return classAdapter.getClassTeacherHistories(classUuid);
    }

    public List<ScheduleWeekInformation> getScheduleWeeks(UUID classUuid, int limitWeeks) {
        return classAdapter.getScheduleWeeks(classUuid, limitWeeks);
    }

    public Date getPotentialEndDate(UUID classUuid, Date startDate, int sessionsCount) {
        return classAdapter.getPotentialEndDate(classUuid, startDate, sessionsCount);
    }

    private List<StudentScheduleDTO> getActiveStudentsInClass(UUID classUuid) {
        return studentScheduleAdapter.findStudentsByClassUuid(classUuid).stream()
                .filter(std -> StudentScheduleStatusEnum.belongsToClass.contains(std.getStatus()))
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(StudentScheduleDTO::getStudentUuid))),
                        ArrayList::new)
                );
    }

    public List<StudentScheduleDTO> getStudentList(StudentScheduleSearchRequest studentScheduleSearchRequest) {
        return studentScheduleAdapter.findStudentsByClassScheduleUuids(studentScheduleSearchRequest);
    }

    public ClassDTO addStudentToClass(UUID classUuid, StudentClassRequest studentClassRequest) {
        studentScheduleAdapter.addStudentSchedule(classUuid, studentClassRequest, ScheduleUpdateTypeEnum.ADDITION);
        return classAdapter.findClassByUuid(classUuid);
    }

    public ClassDTO removeStudentFromClass(UUID classUuid, UUID studentUuid) {
        studentScheduleAdapter.deleteStudentSchedule(classUuid, studentUuid);
        return classAdapter.findClassByUuid(classUuid);
    }

    public ClassDTO updateStudentSessionInClass(UUID classUuid, UUID studentUuid,
                                                StudentSessionRequest studentSessionRequest) {
        studentScheduleAdapter.updateStudentScheduleSessions(classUuid, studentUuid, studentSessionRequest, true);
        return classAdapter.findClassByUuid(classUuid);
    }

    public ClassDTO transferStudentFromClass(UUID classUuid, UUID studentUuid, StudentTransferRequest studentTransferRequest) {
        studentScheduleAdapter.transferStudentSchedule(classUuid, studentUuid, studentTransferRequest);
        return classAdapter.findClassByUuid(classUuid);
    }

    public ClassDTO submitStudentLeaveOfAbsence(UUID classUuid, UUID studentUuid,
                                                StudentLOARequest studentLOARequest) {
        studentScheduleAdapter.updateStudentLeaveOfAbsence(classUuid, studentUuid, studentLOARequest);
        return classAdapter.findClassByUuid(classUuid);
    }

    public BaseSearchResponse<MakeupClassHistory> findMakeUpClassHistoryByCriteria(MakeupClassSearchCriteria criteria) {
        return classAdapter.findMakeUpClassHistoryBy(criteria);
    }

    public BaseSearchResponse<ClassScheduleHistoryDTO> findClassHistoriesByCriteria(ClassScheduleHistorySearchCriteria criteria) {
        return classAdapter.findClassHistoriesBy(criteria);
    }

    public void updateStudentMakeUpClass(UUID historyUuid, MakeUpClassRequest makeUpClassRequest) {
        classScheduleHistoryAdapter.updateStudentMakeUpClass(historyUuid, makeUpClassRequest);
    }

    public void updateStudentMakeUpNote(UUID historyUuid, MakeUpClassRequest makeUpClassRequest) {
        classScheduleHistoryAdapter.updateStudentMakeUpNote(historyUuid, makeUpClassRequest);
    }

    public void revertStudentMakeUpClass(UUID historyUuid) {
        classScheduleHistoryAdapter.revertStudentMakeUpClass(historyUuid);
    }
}
