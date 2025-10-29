package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.*;
import brk.mgmt.common.intf.dto.*;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.student.*;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.repository.ClassRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleHistoryRepository;
import brk.mgmt.persistence.jpa.repository.OrderRepository;
import brk.mgmt.persistence.jpa.repository.StudentScheduleRepository;
import brk.mgmt.persistence.mapper.ClassMapper;
import brk.mgmt.persistence.mapper.ClassScheduleHistoryMapper;
import brk.mgmt.persistence.mapper.StudentScheduleMapper;
import jakarta.persistence.NoResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentScheduleAdapterImpl implements StudentScheduleAdapter {
    ClassScheduleHistoryAdapter classScheduleHistoryAdapter;
    ClassScheduleAdapter classScheduleAdapter;
    StudentAdapter studentAdapter;
    StudentClassHistoryAdapter studentClassHistoryAdapter;
    ClassAdapter classAdapter;

    StudentScheduleRepository studentScheduleRepository;
    StudentScheduleMapper studentScheduleMapper;

    ClassRepository classRepository;
    ClassMapper classMapper;

    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    ClassScheduleHistoryMapper classScheduleHistoryMapper;

    OrderRepository orderRepository;

    @Override
    public List<StudentScheduleDTO> findStudentsByClassUuid(UUID classUuid) {
        return studentScheduleMapper.toStudentScheduleDTOList(studentScheduleRepository.findAllByClassUuid(classUuid));
    }

    @Override
    public List<StudentScheduleDTO> findStudentsByClassScheduleUuids(StudentScheduleSearchRequest studentScheduleSearchRequest) {
        List<UUID> classScheduleUuids = studentScheduleSearchRequest.getClassScheduleUuids() != null ?
                studentScheduleSearchRequest.getClassScheduleUuids() : new ArrayList<>();
        List<StudentSchedule> studentSchedule = studentScheduleSearchRequest.getStudentStatus() == null ?
                studentScheduleRepository.findAllByClassScheduleUuidIn(classScheduleUuids)
                : studentScheduleRepository.findAllByClassScheduleUuidInAndStatus(classScheduleUuids,
                studentScheduleSearchRequest.getStudentStatus());
        return studentScheduleMapper.toStudentScheduleDTOList(
                new ArrayList<>(studentSchedule.parallelStream()
                        .filter(sc -> sc.getStatus() != StudentScheduleStatusEnum.STUDENT_SKIP_CLASS)
                        // get status to display by priority, smallest go first
                        .sorted(Comparator.comparing(sc -> sc.getStatus().ordinal()))
                        .collect(
                                Collectors.toMap(
                                        StudentSchedule::getStudentUuid,
                                        Function.identity(),
                                        (sc1, sc2) -> sc1
                                )
                        )
                        .values())
        );
    }

    @Override
    public void addOrUpdateStudentSchedule(UUID classUuid, StudentClassRequest studentClassRequest,
                                           boolean isPaymentContract) {
        List<StudentSchedule> schedule =
                studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(classUuid,
                        studentClassRequest.getStudentUuid(), StudentScheduleStatusEnum.belongsToClass);
        if (schedule == null || schedule.isEmpty()) {
            log.info("No schedule found for studentUuid {} and classUuid {}",
                    studentClassRequest.getStudentUuid(), classUuid);
            this.addStudentSchedule(classUuid, studentClassRequest, ScheduleUpdateTypeEnum.ADDITION);
        }
        // update students's sessions in the class
        else {
            log.debug("Student already enrolled to the class with uuid {} / classUuid: {}",
                    studentClassRequest.getStudentUuid(), classUuid);
            this.updateStudentScheduleSessions(classUuid, studentClassRequest.getStudentUuid(),
                    new StudentSessionRequest(studentClassRequest.getNumberOfSessions(), null, studentClassRequest.getStartDate()), !isPaymentContract);
        }
    }

    @Override
    public void addStudentSchedule(UUID classUuid, StudentClassRequest studentClassRequest,
                                   ScheduleUpdateTypeEnum scheduleUpdateType) {
        // to ensure information is correct
        StudentDTO studentDTO = studentAdapter.findStudentByUuid(studentClassRequest.getStudentUuid());
        List<ClassScheduleDTO> classScheduleDTOList =
                classScheduleAdapter.findClassScheduleList(classUuid, studentClassRequest.getClassScheduleUuids());
        if (studentClassRequest.getStartDate() == null) {
            studentClassRequest.setStartDate(new Date());
        }
        Date potentialEndDate = classAdapter.getPotentialEndDate(classUuid, studentClassRequest.getStartDate(),
                studentClassRequest.getNumberOfSessions());
        for (ClassScheduleDTO classScheduleDTO : classScheduleDTOList) {
            UUID classScheduleUuid = classScheduleDTO.getUuid();
            List<StudentSchedule> schedule =
                    studentScheduleRepository.findAllByClassScheduleUuidAndStudentUuidAndStatusIn(classScheduleUuid,
                            studentDTO.getUuid(), StudentScheduleStatusEnum.belongsToClass);
            if (schedule != null && !schedule.isEmpty()) {
                // delete old existing loa schedule in the class first, then reschedule later
                if (Boolean.TRUE.equals(studentClassRequest.getReschedule()) &&
                        schedule.stream()
                                .anyMatch(sc -> sc.getStatus() == StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE)) {
                    this.deleteStudentSchedule(classUuid, studentClassRequest.getStudentUuid());
                } else {
                    log.error("Student with uuid {} already enrolled to the class, scheduleUuid: {}", studentDTO.getUuid(),
                            classScheduleUuid);
                    throw new BusinessException("Student already belong to class!");
                }
            }
            // start enrolling to class
            StudentSchedule newStudentSchedule = studentScheduleMapper.toNewStudentScheduleEntity(studentClassRequest,
                    classScheduleDTO, potentialEndDate);
            studentScheduleRepository.save(newStudentSchedule);
            // create class histories
            classScheduleHistoryAdapter.createClassHistoriesAsync(classScheduleDTO.getUuid(),
                    studentScheduleMapper.toStudentScheduleDTO(newStudentSchedule));
            log.info("Add students to schedule done: classScheduleUuid {} / studentUuid {}",
                    classScheduleUuid, newStudentSchedule.getStudentUuid());
        }
        studentAdapter.updateStudentStatusAndNote(studentClassRequest.getStudentUuid(),
                CommonUtil.convertToStudentStatus(studentClassRequest.getStatus()), null);
        studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                .classUuid(classUuid)
                .studentUuid(studentClassRequest.getStudentUuid())
                .updateQuantity(studentClassRequest.getNumberOfSessions())
                .startDate(studentClassRequest.getStartDate())
                .endDate(potentialEndDate)
                .updateType(scheduleUpdateType)
                .note(studentClassRequest.getNote())
                .build());
        // update referenced loa history to maintain mode
        if (studentClassRequest.getLoaHistoryUuid() != null) {
            studentClassHistoryAdapter.updateStudentClassHistory(StudentClassHistoryDTO.builder()
                    .uuid(studentClassRequest.getLoaHistoryUuid())
                    .endDate(studentClassRequest.getStartDate())
                    .status(StudentClassHistoryStatusEnum.MAINTAIN)
                    .build());
        }
        log.info("Add students to class successfully!");
    }

    @Override
    public void deleteStudentSchedule(UUID classUuid, UUID studentUuid) {
        List<StudentScheduleStatusEnum> statusesToDelete = Arrays.asList(
                StudentScheduleStatusEnum.STUDENT_TRIAL,
                StudentScheduleStatusEnum.STUDENT_LEARNING,
                StudentScheduleStatusEnum.STUDENT_IN_DEBT,
                StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE,
                StudentScheduleStatusEnum.STUDENT_COMPLETED,
                StudentScheduleStatusEnum.STUDENT_INACTIVE,
                StudentScheduleStatusEnum.STUDENT_INACTIVE
        );
        List<StudentSchedule> scheduleToDelete =
                studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(classUuid,
                        studentUuid, statusesToDelete);
        if (scheduleToDelete != null && !scheduleToDelete.isEmpty()) {
            scheduleToDelete.forEach(sc -> {
                sc.setStatus(StudentScheduleStatusEnum.STUDENT_SKIP_CLASS);
                sc.setTransferQuantity(0);
                classScheduleHistoryAdapter.removeClassHistoriesAsync(sc.getClassScheduleUuid(), studentUuid, new Date());
            });
            studentAdapter.updateStudentStatusAndNote(studentUuid, CommonUtil.convertToStudentStatus(StudentScheduleStatusEnum.STUDENT_SKIP_CLASS), null);
            studentScheduleRepository.saveAll(scheduleToDelete);
            studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                    .classUuid(classUuid)
                    .studentUuid(studentUuid)
                    .updateQuantity(scheduleToDelete.get(0).getRegisteredQuantity())
                    .startDate(new Date())
                    .updateType(ScheduleUpdateTypeEnum.STUDENT_SKIP_CLASS)
                    .build());
        }
    }

    @Override
    public void updateStudentScheduleSessions(UUID classUuid, UUID studentUuid,
                                              StudentSessionRequest studentSessionRequest, boolean isManuallyUpdate) {
        log.info("[UpdateStudentScheduleSessions] studentUuid: {}", studentUuid);
        SimpleDateFormat dateFormatter = new SimpleDateFormat(DefaultConstant.DEFAULT_DATE_FORMAT);
        List<StudentSchedule> scheduleToUpdate = findActiveStudentScheduleList(classUuid, studentUuid);
        scheduleToUpdate.forEach(studentSchedule -> {
            int registeredSessions = studentSchedule.getRegisteredQuantity();
            int completedSessions = studentSchedule.getCompletedQuantity();
            studentSchedule.setRegisteredQuantity(registeredSessions + studentSessionRequest.getNumberOfSessions());
            Date startDate = studentSessionRequest.getStartDate() != null ? studentSessionRequest.getStartDate() : studentSchedule.getStartDate();
            studentSchedule.setOldEndDate(studentSchedule.getEndDate());
            log.info("[UpdateStudentScheduleSessions] endDate before update: {}", dateFormatter.format(studentSchedule.getEndDate()));
            Date potentialEndDate = classAdapter.getPotentialEndDate(classUuid, startDate,
                    registeredSessions + studentSessionRequest.getNumberOfSessions());
            studentSchedule.setEndDate(potentialEndDate);
            log.info("[UpdateStudentScheduleSessions] endDate after updated: {}",
                    dateFormatter.format(studentSchedule.getEndDate()));
            studentSessionRequest.setNote(studentSessionRequest.getNote());
            if (studentSchedule.getRegisteredQuantity() < completedSessions) {
                studentSchedule.setStatus(StudentScheduleStatusEnum.STUDENT_IN_DEBT);
            } else {
                studentSchedule.setStatus(StudentScheduleStatusEnum.STUDENT_LEARNING);
            }
        });
        studentScheduleRepository.saveAll(scheduleToUpdate);
        studentAdapter.updateStudentStatusAndNote(studentUuid,
                CommonUtil.convertToStudentStatus(scheduleToUpdate.get(0).getStatus()), null);
        if (isManuallyUpdate) {
            studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                    .classUuid(classUuid)
                    .studentUuid(studentUuid)
                    .updateQuantity(studentSessionRequest.getNumberOfSessions())
                    .startDate(new Date())
                    .endDate(null)
                    .updateType(studentSessionRequest.getNumberOfSessions() > 0 ? ScheduleUpdateTypeEnum.ADDITION : ScheduleUpdateTypeEnum.SUBTRACTION)
                    .note(studentSessionRequest.getNote())
                    .build());
        }
    }

    @Override
    public void transferStudentSchedule(UUID classUuid, UUID studentUuid,
                                        StudentTransferRequest studentTransferRequest) {
        // update current schedule (transfer from) of students
        List<StudentSchedule> scheduleToUpdate = findActiveStudentScheduleList(classUuid, studentUuid);
        scheduleToUpdate.forEach(sc -> {
            int registeredSessions = sc.getRegisteredQuantity();
            int completedSessions = sc.getCompletedQuantity();
            int transferredSessions = sc.getTransferQuantity() + studentTransferRequest.getNumberOfSessions();
            sc.setEndDate(studentTransferRequest.getCurrentScheduleEndDate());
            sc.setTransferQuantity(transferredSessions);
            sc.setDescription(studentTransferRequest.getNote());
            int remainingSessions = registeredSessions - (completedSessions + transferredSessions);
            if (remainingSessions < 0) {
                // TODO remove later (invalid status) because transfer class does not allow debt sessions
                sc.setStatus(StudentScheduleStatusEnum.STUDENT_IN_DEBT);
            } else {
                sc.setStatus(StudentScheduleStatusEnum.STUDENT_SKIP_CLASS);
            }
            classScheduleHistoryAdapter.removeClassHistoriesAsync(sc.getClassScheduleUuid(), studentUuid, studentTransferRequest.getCurrentScheduleEndDate());
        });
        studentScheduleRepository.saveAll(scheduleToUpdate);
        studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                .classUuid(classUuid)
                .studentUuid(studentUuid)
                .updateQuantity(studentTransferRequest.getNumberOfSessions())
                .refUuid(studentTransferRequest.getNewClassUuid())
                .startDate(new Date())
                .endDate(null)
                .updateType(ScheduleUpdateTypeEnum.TRANSFER_FROM)
                .note(studentTransferRequest.getNote())
                .build());

        // add new schedule (transfer to) for students
        Class transferClass = classRepository.findById(studentTransferRequest.getNewClassUuid()).orElse(null);
        if (transferClass == null) {
            log.error("Cannot find class with UUID: {}", classUuid);
            throw new NoResultException();
        }
        StudentClassRequest studentClassRequest =
                new StudentClassRequest(transferClass.getSchedule().stream().map(ClassSchedule::getUuid).toList(),
                        studentUuid,
                        studentTransferRequest.getNewScheduleStartDate(), studentTransferRequest.getNumberOfSessions(),
                        studentTransferRequest.getNote(), StudentScheduleStatusEnum.STUDENT_LEARNING, null, null);
        addStudentSchedule(studentTransferRequest.getNewClassUuid(), studentClassRequest,
                ScheduleUpdateTypeEnum.TRANSFER_TO);
    }

    @Override
    public void updateStudentLeaveOfAbsence(UUID classUuid, UUID studentUuid, StudentLOARequest studentLOARequest) {
        List<StudentSchedule> scheduleToUpdate = findActiveStudentScheduleList(classUuid, studentUuid);
        // update students's schedule
        List<ClassScheduleHistory> histories = new ArrayList<>();
        int loaSessions = Optional.ofNullable(studentLOARequest.getLoaSessions()).orElse(0) + 1;
        Date effectiveDate = studentLOARequest.getEffectiveDate();
        String note = studentLOARequest.getNote();
        scheduleToUpdate.forEach(sc -> {
            sc.setLoaEffectiveDate(effectiveDate);
            sc.setLoaQuantity(loaSessions);
            sc.setStatus(StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE);
            sc.setDescription(note);
            histories.addAll(
                    classScheduleHistoryRepository.findAllByClassScheduleUuidAndStudentUuidAndScheduleDateGreaterThanEqualAndHistoryStatusNotIn(
                            sc.getClassScheduleUuid(),
                            studentUuid,
                            effectiveDate,
                            List.of(
                                    ClassScheduleHistoryStatusEnum.CHECKED_IN,
                                    ClassScheduleHistoryStatusEnum.ABSENCE,
                                    ClassScheduleHistoryStatusEnum.MAKE_UP_UNCOMPLETED,
                                    ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED
                            ))
            );
        });
        classScheduleHistoryRepository.deleteAll(histories);
        studentScheduleRepository.saveAll(scheduleToUpdate);

        // update students's status & note
        studentAdapter.updateStudentStatusAndNote(studentUuid, CommonUtil.convertToStudentStatus(StudentScheduleStatusEnum.STUDENT_LEAVE_OF_ABSENCE), null);
        studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                .classUuid(classUuid)
                .studentUuid(studentUuid)
                .updateQuantity(loaSessions)
                .startDate(effectiveDate)
                .endDate(null)
                .updateType(ScheduleUpdateTypeEnum.LOA)
                .note(note)
                .build());
    }

    @Override
    public StudentDTO disableStudentSchedule(UUID studentUuid, StudentDisabledRequest studentDisabledRequest) {
        StudentDTO studentDTO = studentAdapter.findStudentByUuid(studentUuid);

        List<StudentSchedule> studentSchedule = studentScheduleRepository.findAllByStudentUuidAndStatusIn(studentUuid
                , StudentScheduleStatusEnum.belongsToClass);
        Map<UUID, Integer> classToSkip = new HashMap<>();
        if (studentSchedule != null && !studentSchedule.isEmpty()) {
            LocalDateTime disabledDateTime =
                    Optional.ofNullable(DateTimeUtil.toICTLocalDate(studentDisabledRequest.getDisabledDate()))
                            .map(LocalDate::atStartOfDay).orElse(LocalDateTime.now());
            studentSchedule.forEach(sc -> {
                classScheduleHistoryAdapter.removeClassHistoriesAsync(sc.getClassScheduleUuid(), studentUuid,
                        DateTimeUtil.fromICTLocalDate(disabledDateTime.toLocalDate()));
                sc.setStatus(StudentScheduleStatusEnum.STUDENT_INACTIVE);
                classToSkip.put(sc.getClassSchedule().getClassUuid(), sc.getRegisteredQuantity());
            });
            studentScheduleRepository.saveAll(studentSchedule);
            classToSkip.forEach((classUuid, registeredQuantity) ->
                    studentClassHistoryAdapter.addStudentClassHistory(StudentClassHistoryDTO.builder()
                            .classUuid(classUuid)
                            .studentUuid(studentUuid)
                            .updateQuantity(registeredQuantity)
                            .startDate(studentDisabledRequest.getDisabledDate())
                            .updateType(ScheduleUpdateTypeEnum.STUDENT_SKIP_CLASS)
                            .build()));

            studentDTO.setStatus(StudentStatusEnum.STD_INACTIVE);
            studentDTO.setNote(studentDisabledRequest.getNote());
            studentDTO.setStatusUpdatedAt(disabledDateTime);
            studentAdapter.updateStudent(studentUuid, studentDTO);
        }

        return studentDTO;
    }

    @Override
    public List<StudentAttendanceInformation> findAllStudentHistoriesInClass(UUID studentUuid,
                                                                             StudentHistorySearchCriteria criteria) {
        List<ClassScheduleHistory> histories;
        if (criteria.getFrom() == null || criteria.getTo() == null) {
            histories =
                    classScheduleHistoryRepository.findAllByStudentUuidAndActiveClassAndScheduleStatusInAndHistoryStatusInAndBefore(studentUuid,
                            criteria.getClassUuid(),
                            StudentScheduleStatusEnum.belongsToClass,
                            List.of(ClassScheduleHistoryStatusEnum.values()),
                            new Date());
        } else {
            histories =
                    classScheduleHistoryRepository.findAllByStudentUuidAndActiveClassAndScheduleStatusInAndHistoryStatusInAndBetween(studentUuid,
                            criteria.getClassUuid(),
                            StudentScheduleStatusEnum.belongsToClass,
                            List.of(ClassScheduleHistoryStatusEnum.values()),
                            criteria.getFrom(), criteria.getTo());
        }
        return classScheduleHistoryMapper.toStudentAttendanceHistories(histories);
    }

    @Override
    public List<ClassDTO> findLearningClassesByStudentUuidAndContractType(UUID studentUuid, PaymentContractTypeEnum contractType) {
        Set<UUID> learningClassUuids = studentScheduleRepository.findAllByStudentUuidAndStatusIn(studentUuid,
                        StudentScheduleStatusEnum.belongsToClass).stream()
                .map(ss -> ss.getClassSchedule().getClassUuid())
                .collect(Collectors.toSet());

        Set<UUID> classUuidsWithContract = orderRepository.findClassUuidsByStudentUuid(studentUuid);
        // in case of VIRTUAL_CONTRACT, remove all class that already have payment_contract
        if (PaymentContractTypeEnum.VIRTUAL_CONTRACT == contractType) {
            learningClassUuids.removeAll(classUuidsWithContract);
        }

        return classMapper.toClassDTOList(IterableUtils.toList(classRepository.findAllById(learningClassUuids)));
    }

    @Override
    public List<StudentScheduleDTO> getAllActiveSchedule(Date scheduleDate) {
        // excludes inactive & loa schedule
        List<StudentSchedule> expiringSchedule =
                studentScheduleRepository.findAllByEndDateGreaterThanEqualAndStatusIn(scheduleDate,
                        Arrays.asList(StudentScheduleStatusEnum.STUDENT_TRIAL, StudentScheduleStatusEnum.STUDENT_LEARNING,
                                StudentScheduleStatusEnum.STUDENT_IN_DEBT, StudentScheduleStatusEnum.STUDENT_COMPLETED));
        return studentScheduleMapper.toStudentScheduleDTOList(expiringSchedule.stream()
                .filter(s -> s.getClassSchedule().getStatus() == ClassStatusEnum.ACTIVE)
                .toList());
    }

    private List<StudentSchedule> findActiveStudentScheduleList(UUID classUuid, UUID studentUuid) {
        List<StudentSchedule> schedule =
                studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(classUuid,
                        studentUuid, StudentScheduleStatusEnum.belongsToClass);
        if (schedule == null || schedule.isEmpty()) {
            log.error("Schedule list of studentUuid {} and classUuid {} are invalid", studentUuid, classUuid);
            throw new BusinessException("Invalid operation on students schedule!");
        }
        return schedule;
    }
}
