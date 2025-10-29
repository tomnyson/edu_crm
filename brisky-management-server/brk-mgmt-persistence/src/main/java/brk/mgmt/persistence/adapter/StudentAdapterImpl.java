package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.StudentAdapter;
import brk.mgmt.common.intf.dto.*;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.invoices.PaymentContractTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.BaseSearchCriteria;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.admin.*;
import brk.mgmt.common.intf.model.student.*;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.common.util.HistoryStateTransitionUtil;
import brk.mgmt.common.util.StudentClassHistoryConstant;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.*;
import brk.mgmt.persistence.jpa.repository.*;
import brk.mgmt.persistence.mapper.*;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.security.AppSecurityContext;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static omnibox.springframework.restinterface.constants.DefaultConstant.DEFAULT_PASSWORD;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentAdapterImpl implements StudentAdapter {
    UserRepository userRepository;
    UserMapper userMapper;

    StudentRepository studentRepository;
    StudentMapper studentMapper;

    ClassRepository classRepository;
    ClassMapper classMapper;

    StudentScheduleRepository studentScheduleRepository;
    StudentScheduleMapper studentScheduleMapper;

    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    ClassScheduleHistoryMapper classScheduleHistoryMapper;

    StudentDebtRepository studentDebtRepository;
    StudentDebtMapper studentDebtMapper;

    StudentClassHistoryRepository studentClassHistoryRepository;
    StudentClassHistoryMapper studentClassHistoryMapper;

    InvoiceRepository invoiceRepository;
    InvoiceMapper invoiceMapper;

    PackageMapper packageMapper;
    ClassScheduleMapper classScheduleMapper;

    @Override
    public StudentDTO findStudentByUuid(UUID studentUuid) {
        Student student = studentRepository.findById(studentUuid).orElse(null);
        if (student == null) {
            log.error("Cannot find students with UUID: {}", studentUuid);
            throw new NoResultException();
        }
        return studentMapper.toStudentDTO(student);
    }

    @Override
    public StudentDTO createStudent(StudentDTO studentRequest) {
        validateStudentCreationRequest(studentRequest);

        Student newStudent = studentMapper.toStudentEntity(studentRequest);
        newStudent.setStatusUpdatedAt(LocalDateTime.now());
        newStudent = studentRepository.save(this.fillStudentPrimaryData(newStudent, studentRequest));
        return studentMapper.toStudentDTO(newStudent);
    }

    @Override
    public StudentDTO updateStudent(UUID uuid, StudentDTO studentRequest) {
        Student student = studentRepository.findById(uuid).orElse(null);
        if (student == null) {
            log.error("Cannot find students with UUID: {}", uuid);
            throw new NoResultException();
        }

        this.fillStudentPrimaryData(student, studentRequest);
        student.setStatus(studentRequest.getStatus());
        student.setNote(studentRequest.getNote());
        student.setSubNote(studentRequest.getSubNote());
        student.setStatusUpdatedAt(studentRequest.getStatusUpdatedAt() != null
                ? studentRequest.getStatusUpdatedAt()
                : LocalDateTime.now());
        return studentMapper.toStudentDTO(studentRepository.save(student));
    }

    @Override
    public void updateStudentNote(UUID studentUuid, String note, boolean isSubNote) {
        Student student = studentRepository.findById(studentUuid).orElseThrow(NoResultException::new);
        if (isSubNote) {
            student.setSubNote(note);
        } else {
            student.setNote(note);
        }
        studentRepository.save(student);
    }

    private Student fillStudentPrimaryData(Student student, StudentDTO studentRequest) {
        UUID branchUuid = studentRequest.getBranchUuids().get(0);
        User parent = getOrCreateParent(studentRequest.getParent(), branchUuid.toString());
        student.setParentUuid(parent != null ? parent.getUuid() : null);
        User parent2 = getOrCreateParent(studentRequest.getParent2(), branchUuid.toString());
        student.setParent2Uuid(parent2 != null ? parent2.getUuid() : null);

        student.setFirstName(studentRequest.getFirstName());
        student.setLastName(studentRequest.getLastName());
        student.setDisplayName(studentRequest.getDisplayName());
        student.setUsername(studentRequest.getUsername());
        student.setBirthday(studentRequest.getBirthday());
        String mobileNumber = CommonUtil.trailingFirstZero(studentRequest.getMobile());
        student.setMobile(mobileNumber == null ? "-" : mobileNumber);
        student.setReferralSource(studentRequest.getReferralSource());
        student.setEntranceTestResult(studentRequest.getEntranceTestResult());
        String password = studentRequest.getPassword();
        student.setPassword(StringUtils.isBlank(password) ? DEFAULT_PASSWORD : password);
        student.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
        student.setCountry(DefaultConstant.DEFAULT_COUNTRY);
        return student;
    }

    private User getOrCreateParent(UserDTO parentDTO, String branchUuid) {
        if (parentDTO == null) {
            return null;
        }
        User parent = userRepository.findFirstByMobileAndUsername(parentDTO.getMobile(), parentDTO.getUsername());
        if (parent == null && parentDTO.getUuid() != null) {
            parent = userRepository.findById(parentDTO.getUuid()).orElse(null);
        }
        if (parent == null) {
            parent = userMapper.toUserEntity(parentDTO);
            parent.setBranchUuids(Collections.singletonList(branchUuid).toString());
            parent.setFirstName(parentDTO.getFirstName());
            parent.setRoles(PrincipalRole.PARENT);
            parent.setStatus(UserStatusEnum.ACTIVE);
            String mobileNumber = CommonUtil.trailingFirstZero(parentDTO.getMobile());
            parent.setMobile(mobileNumber == null ? "-" : mobileNumber);
            parent.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
            parent.setCountry(DefaultConstant.DEFAULT_COUNTRY);
            String password = parentDTO.getPassword();
            parent.setPassword(StringUtils.isBlank(password) ? DEFAULT_PASSWORD : password);
            parent = userRepository.save(parent);
        }
        return parent;
    }

    private void validateStudentCreationRequest(StudentDTO request) {
        if (request.getUsername() == null) {
            log.error("Username is required!");
            throw new IllegalArgumentException("serviceError.usernameRequired");
        }

        // student creation can only have 1 branchUuid in the request
        UUID branchUuid = request.getBranchUuids().get(0);
        if (studentRepository.findFirstByBranchUuidsContainingAndUsername(branchUuid.toString(), request.getUsername()) != null) {
            log.error("Student with id {} is already existed!", request.getUsername());
            throw new NonUniqueResultException("serviceError.studentExisted");
        }
    }

    @Override
    public BaseSearchResponse<StudentDTO> findStudentsBy(StudentSearchCriteria criteria) {
        Specification<Student> specs = Specification.where(StudentRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(StudentRepository.withName(criteria.getAny()))
                .and(StudentRepository.withParentName(criteria.getParentName()))
                .and(StudentRepository.withParentPhone(CommonUtil.trailingFirstZero(criteria.getParentPhone())))
                .and(StudentRepository.withBirthdayInMonth(criteria.getBirthdayInMonth()))
                .and(StudentRepository.withStudentStatus(criteria.getStatus()))
                .and(StudentRepository.withReferralSource(criteria.getReferralSource()))
                .and(StudentRepository.withStudentExcludedStatuses(criteria.getExcludedStatuses()));
        Page<Student> studentPaging = studentRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<StudentDTO> results =
                studentMapper.toStudentDTOList(studentPaging.getContent());
        if (!criteria.isCompactLoad()) {
            results.forEach(student -> {
                List<StudentSchedule> studentSchedules =
                        studentScheduleRepository.findAllByStudentUuidAndStatusIn(student.getUuid(),
                                StudentScheduleStatusEnum.belongsToClass);
                if (!studentSchedules.isEmpty()) {
                    student.setSchedule(studentScheduleMapper.toStudentScheduleDTOList(studentSchedules));
                }
            });
        }
        return BaseSearchResponse.<StudentDTO>builder()
                .total(studentPaging.getTotalElements())
                .currentPage(studentPaging.getNumber())
                .results(results)
                .build();
    }

    @Override
    public void updateStudentStatusAndNote(UUID studentUuid, StudentStatusEnum statusEnum, String note) {
        Student student = studentRepository.findById(studentUuid).orElse(null);
        if (student == null || !StudentStatusEnum.studentStatuses.contains(student.getStatus())) {
            log.error("Student with uuid {} cannot be found!", studentUuid);
            throw new NoResultException("Invalid students!");
        }
        StudentStatusEnum newStatus = this.correctStudentStatus(student.getStatus(), statusEnum);
        if (student.getStatus() != newStatus) {
            log.info("Student with uuid {} changed status: olsStatus {}, newStatus {}", studentUuid,
                    student.getStatus(), newStatus);
            student.setStatus(newStatus);
            student.setStatusUpdatedAt(LocalDateTime.now());
            student.setNote(note);
            studentRepository.save(student);
        }
    }

    private StudentStatusEnum correctStudentStatus(StudentStatusEnum oldStatus, StudentStatusEnum newStatus) {
        if (newStatus == null) {
            return oldStatus;
        }

        if (oldStatus == StudentStatusEnum.STD_TRIAL && newStatus == StudentStatusEnum.STD_IN_DEBT) {
            return StudentStatusEnum.STD_TRIAL_IN_DEBT;
        }

        return newStatus;
    }

    @Override
    public void createOrUpdateAttendance(AttendanceUpdateRequest attendanceUpdateRequest) {
        ClassScheduleHistoryStatusEnum newStatus = attendanceUpdateRequest.getStatus();
        List<AttendanceUpdateData> requestData = attendanceUpdateRequest.getAttendanceUpdates();
        List<UUID> historyUuids = requestData.stream().map(AttendanceUpdateData::getHistoryUuid).toList();
        List<ClassScheduleHistory> histories = classScheduleHistoryRepository.findAllByUuidIn(historyUuids);
        if (!histories.isEmpty()) {
            histories.forEach(history -> {
                ClassScheduleHistoryStatusEnum oldStatus = history.getHistoryStatus();
                AttendanceUpdateData data =
                        requestData.stream().filter(x -> x.getHistoryUuid().equals(history.getUuid())).findFirst().get();
                updateHistoryStatus(history, newStatus, data);
                List<StudentSchedule> studentSchedule =
                        IterableUtils.toList(studentScheduleRepository.saveAll(getStudentScheduleListToUpdate(history, oldStatus,
                                newStatus)));
                if (!studentSchedule.isEmpty()) {
                    this.updateStudentStatusAndNote(history.getStudentUuid(),
                            CommonUtil.convertToStudentStatus(studentSchedule.get(0).getStatus()), null);
                }
            });
            classScheduleHistoryRepository.saveAll(histories);
        }
    }

    private List<StudentSchedule> getStudentScheduleListToUpdate(ClassScheduleHistory history, ClassScheduleHistoryStatusEnum oldStatus,
                                                                 ClassScheduleHistoryStatusEnum newStatus) {
        log.info("[StudentCheckIn] studentUuid: {}", history.getStudentUuid());
        List<StudentSchedule> studentSchedule =
                studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(history.getClassSchedule().getClassUuid(),
                        history.getStudentUuid(), StudentScheduleStatusEnum.belongsToClass);
        if (studentSchedule == null) {
            studentSchedule = new ArrayList<>();
        } else {
            SimpleDateFormat dateFormatter = new SimpleDateFormat(DefaultConstant.DEFAULT_DATE_FORMAT);
            int consumedSessions = 0;
            if (HistoryStateTransitionUtil.isClassHistoryConsumed(oldStatus, newStatus)) {
                consumedSessions = 1;
            } else if (HistoryStateTransitionUtil.isClassHistoryReverted(oldStatus, newStatus)) {
                consumedSessions = -1;
            }
            List<ClassSchedule> classScheduleList =
                    studentSchedule.stream().map(StudentSchedule::getClassSchedule).toList();
            for (StudentSchedule schedule : studentSchedule) {
                int completedSessions = schedule.getCompletedQuantity();
                int registeredSessions = schedule.getRegisteredQuantity();
                if (consumedSessions == 0 && newStatus == ClassScheduleHistoryStatusEnum.LEAVE_OF_ABSENCE) {
                    schedule.setOldEndDate(schedule.getEndDate());
                    log.info("[StudentCheckIn] endDate before update: {}", dateFormatter.format(schedule.getEndDate()));
                    schedule.setEndDate(DateTimeUtil.renewEndDate(schedule.getEndDate(),
                            classScheduleMapper.toAllActiveClassScheduleDTOList(classScheduleList)));
                    log.info("[StudentCheckIn] endDate after updated: {}", dateFormatter.format(schedule.getEndDate()));
                } else {
                    schedule.setCompletedQuantity(completedSessions + consumedSessions);
                    if (registeredSessions > schedule.getCompletedQuantity()) {
                        schedule.setStatus(StudentScheduleStatusEnum.STUDENT_LEARNING);
                    } else if (registeredSessions == schedule.getCompletedQuantity()) {
                        schedule.setStatus(StudentScheduleStatusEnum.STUDENT_COMPLETED);
                    } else {
                        schedule.setStatus(StudentScheduleStatusEnum.STUDENT_IN_DEBT);
                    }
                }
            }
        }
        return studentSchedule;
    }

    @Override
    public BaseSearchResponse<AttendanceHistoryInformation> findAttendanceHistories(AttendanceHistorySearchCriteria criteria) {
        UUID teacherUuid = criteria.getTeacherUuid();
        if (CommonUtil.isTeacher(AppSecurityContext.getAuthentication())
                // temporary force teachers search by their own uuid
                && !AppSecurityContext.getUserUuid().equals(teacherUuid)) {
            teacherUuid = AppSecurityContext.getUserUuid();
        }
        Specification<ClassScheduleHistory> specs =
                Specification.where(ClassScheduleHistoryRepository.withBranchUuid(criteria.getBranchUuid()))
                        .and(ClassScheduleHistoryRepository.withActiveClass())
                        .and(ClassScheduleHistoryRepository.withActiveSchedule())
                        .and(ClassScheduleHistoryRepository.withTeacherUuid(teacherUuid))
                        .and(ClassScheduleHistoryRepository.withStudentUuid(criteria.getStudentUuid()))
                        .and(ClassScheduleHistoryRepository.withClassUuid(criteria.getClassUuid()))
                        .and(ClassScheduleHistoryRepository.withStatuses(Optional.ofNullable(criteria.getStatus()).map(List::of).orElse(null)))
                        .and(ClassScheduleHistoryRepository.withinDateRange(criteria.getFrom(), criteria.getTo()));
        Page<ClassScheduleHistory> historiesPaging = classScheduleHistoryRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<AttendanceHistoryInformation> results = classScheduleHistoryMapper.toAttendanceHistories(historiesPaging.getContent());
        return BaseSearchResponse.<AttendanceHistoryInformation>builder()
                .total(historiesPaging.getTotalElements())
                .currentPage(historiesPaging.getNumber())
                .results(results)
                .build();
    }

    @Override
    public StudentClassHistoryInformation getStudentClassHistories(UUID studentUuid) {
        Map<String, StudentHistoryInformation> historyInformationMap = new HashMap<>();
        List<StudentClassHistory> studentClassHistories = studentClassHistoryRepository.findAllByStudentUuid(studentUuid);
        Map<Pair<UUID, String>, List<StudentClassHistory>> historiesMapByClassUuid = studentClassHistories.stream()
                .collect(Collectors.groupingBy(sch -> Pair.of(sch.getClassUuid(), sch.getClassEntity().getClassName()),
                        Collectors.mapping(x -> x,
                                Collectors.toList())));
        List<Invoice> invoices = invoiceRepository.findAllByStudentUuidOrderByCreationDateDesc(studentUuid);

        int checkedInQuantity = 0;
        int absenceQuantity = 0;
        int madeUpQuantity = 0;
        int makeUpUncompletedQuantity = 0;
        for (var historiesByClassUuid : historiesMapByClassUuid.entrySet()) {
            UUID classUuid = historiesByClassUuid.getKey().getLeft();
            String className = historiesByClassUuid.getKey().getRight();
            List<Invoice> classInvoices = invoices.stream()
                    .filter(i -> i.getOrders().stream()
                            .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.COURSE)
                            .anyMatch(o -> classUuid.equals(o.getClassUuid())))
                    .toList();
            for (int i = 0; i < classInvoices.size() + 1; i++) {
                Invoice invoice = i < classInvoices.size() ? classInvoices.get(i) : null;
                List<StudentClassHistory> scHistories = historiesByClassUuid.getValue().stream()
                        .filter(sch -> invoice != null ? invoice.getUuid().equals(sch.getInvoiceUuid()) :
                                sch.getInvoiceUuid() == null)
                        .sorted(Comparator.comparing(AuditableBaseEntity::getCreatedAt).reversed())
                        .toList();
                List<StudentHistoryDetailsInformation> studentHistoryDetails = new ArrayList<>();
                if (!scHistories.isEmpty()) {
                    Map<ClassScheduleHistoryStatusEnum, List<ClassScheduleHistory>> histories =
                            classScheduleHistoryRepository.findAllByStudentUuidAndActiveClassAndScheduleStatusInAndHistoryStatusInAndBefore(studentUuid,
                                    classUuid,
                                    StudentScheduleStatusEnum.belongsToClass,
                                    ClassScheduleHistoryStatusEnum.checkedInStates,
                                    new Date()
                            ).stream().collect(Collectors.groupingBy(
                                    ClassScheduleHistory::getHistoryStatus,
                                    Collectors.mapping(ch -> ch, Collectors.toList())
                            ));
                    checkedInQuantity =
                            Optional.ofNullable(histories.get(ClassScheduleHistoryStatusEnum.CHECKED_IN)).orElse(new ArrayList<>()).size();
                    absenceQuantity = Optional.ofNullable(histories.get(ClassScheduleHistoryStatusEnum.ABSENCE)).orElse(new ArrayList<>()).size();
                    madeUpQuantity = Optional.ofNullable(histories.get(ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED)).orElse(new ArrayList<>()).size();
                    makeUpUncompletedQuantity =
                            Optional.ofNullable(histories.get(ClassScheduleHistoryStatusEnum.MAKE_UP_UNCOMPLETED)).orElse(new ArrayList<>()).size();

                    List<Order> courseOrders = new ArrayList<>();
                    if (invoice != null) {
                        courseOrders = invoice.getOrders().stream()
                                .filter(o -> o.getPackageEntity().getPackageType() == PackageTypeEnum.COURSE
                                        && classUuid.equals(o.getClassUuid()))
                                .toList();
                    }
                    if (!courseOrders.isEmpty()) {
                        Package packageEntity = courseOrders.get(0).getPackageEntity();
                        scHistories.stream()
                                .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.PAYMENT_CONTRACT)
                                .findFirst().ifPresent(paymentHistory -> studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                        .name(packageEntity.getPackageName())
                                        .totalSessions(paymentHistory.getUpdateQuantity())
                                        .className(className)
                                        .startDate(paymentHistory.getStartDate())
                                        .endDate(paymentHistory.getEndDate())
                                        .note(paymentHistory.getNote())
                                        .build()));
                    }
                    // students's adding sessions information
                    List<StudentClassHistory> addingHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.ADDITION).toList();
                    for (StudentClassHistory addingHistory : addingHistories) {
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.ADDING_SESSIONS.concat(addingHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(addingHistory.getUpdateQuantity())
                                .startDate(addingHistory.getStartDate())
                                .endDate(addingHistory.getEndDate())
                                .className(className)
                                .note(addingHistory.getNote())
                                .build());
                    }
                    // students's subtract sessions information
                    List<StudentClassHistory> subtractHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.SUBTRACTION).toList();
                    for (StudentClassHistory subtractHistory : subtractHistories) {
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.SUBTRACT_SESSIONS.concat(subtractHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(subtractHistory.getUpdateQuantity())
                                .startDate(subtractHistory.getStartDate())
                                .endDate(subtractHistory.getEndDate())
                                .className(className)
                                .note(subtractHistory.getNote())
                                .build());
                    }
                    // students's transfer information
                    List<StudentClassHistory> transferFromHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.TRANSFER_FROM).toList();
                    for (StudentClassHistory transferFromHistory : transferFromHistories) {
                        Class classEntity = classRepository.findById(transferFromHistory.getRefUuid()).orElse(null);
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.TRANSFER_FROM_SESSIONS.concat(transferFromHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(transferFromHistory.getUpdateQuantity())
                                .startDate(transferFromHistory.getStartDate())
                                .endDate(transferFromHistory.getEndDate())
                                .className(classEntity != null ? classEntity.getClassName() : "")
                                .note(transferFromHistory.getNote())
                                .build());
                    }
                    List<StudentClassHistory> transferToHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.TRANSFER_TO).toList();
                    for (StudentClassHistory transferToHistory : transferToHistories) {
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.TRANSFER_TO_SESSIONS.concat(transferToHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(transferToHistory.getUpdateQuantity())
                                .startDate(transferToHistory.getStartDate())
                                .endDate(transferToHistory.getEndDate())
                                .className(className)
                                .note(transferToHistory.getNote())
                                .build());
                    }
                    // students's loa information
                    List<StudentClassHistory> loaHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.LOA).toList();
                    for (StudentClassHistory loaHistory : loaHistories) {
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.LOA_SESSIONS.concat(loaHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(loaHistory.getUpdateQuantity())
                                .className(className)
                                .startDate(loaHistory.getStartDate())
                                .endDate(loaHistory.getEndDate())
                                .note(loaHistory.getNote())
                                .build());
                    }
                    // students's skip class information
                    List<StudentClassHistory> skippedHistories = scHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.STUDENT_SKIP_CLASS).toList();
                    for (StudentClassHistory skippedHistory : skippedHistories) {
                        studentHistoryDetails.add(StudentHistoryDetailsInformation.builder()
                                .name(StudentClassHistoryConstant.SKIP_CLASS_SESSIONS.concat(skippedHistory.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))))
                                .totalSessions(skippedHistory.getUpdateQuantity())
                                .className(className)
                                .startDate(skippedHistory.getStartDate())
                                .endDate(skippedHistory.getEndDate())
                                .note(skippedHistory.getNote())
                                .build());
                    }
                }
                if (!studentHistoryDetails.isEmpty()) {
                    String invoiceId;
                    if (invoice != null) {
                        if (invoice.getContractType() != PaymentContractTypeEnum.VIRTUAL_CONTRACT) {
                            invoiceId = invoice.getInvoiceId();
                        } else {
                            invoiceId = StudentClassHistoryConstant.ADDING_VIRTUAL_INVOICE.concat(invoice.getInvoiceId());
                        }
                    } else if (studentHistoryDetails.stream().anyMatch(x -> x.getName().contains(StudentClassHistoryConstant.TRANSFER_TO_SESSIONS))) {
                        invoiceId = StudentClassHistoryConstant.TRANSFER_NONE_INVOICE.concat(className);
                    } else {
                        invoiceId = StudentClassHistoryConstant.ADDING_NONE_INVOICE.concat(className);
                    }
                    historyInformationMap.put(invoiceId,
                            StudentHistoryInformation.builder()
                                    .details(studentHistoryDetails)
                                    .classUuid(classUuid)
                                    .completedQuantity(checkedInQuantity)
                                    .absenceQuantity(absenceQuantity)
                                    .madeUpQuantity(madeUpQuantity)
                                    .makeUpUncompletedQuantity(makeUpUncompletedQuantity)
                                    .build());
                }
            }
        }

        return StudentClassHistoryInformation.builder()
                .classHistoryDetails(historyInformationMap)
                .build();
    }

    @Override
    public void addOrUpdateStudentDebt(StudentDebtDTO studentDebtDTO) {
        StudentDebt studentDebt = studentDebtMapper.toStudentDebtEntity(studentDebtDTO);
        if (studentDebtDTO.getUuid() != null) {
            studentDebt.setUuid(studentDebtDTO.getUuid());
        }

        if (List.of(StudentDebtTypeEnum.LEARNING_IN_DEBT, StudentDebtTypeEnum.COMING_DEBT,
                StudentDebtTypeEnum.BAD_DEBT).contains(studentDebt.getDebtType())) {
            List<StudentScheduleStatusEnum> validStatuses = studentDebt.getDebtType() == StudentDebtTypeEnum.COMING_DEBT ?
                    List.of(StudentScheduleStatusEnum.STUDENT_TRIAL, StudentScheduleStatusEnum.STUDENT_LEARNING)
                    : List.of(StudentScheduleStatusEnum.STUDENT_IN_DEBT);
            List<StudentSchedule> schedule =
                    studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(studentDebtDTO.getClassUuid(),
                            studentDebtDTO.getStudentUuid(), validStatuses);
            if (schedule == null || schedule.isEmpty()) {
                log.error("Student with uuid {} not found or has invalid status, classUuid {}",
                        studentDebtDTO.getStudentUuid(), studentDebtDTO.getClassUuid());
                throw new BusinessException("Student is not found or has invalid status!");
            }

            studentDebt.setStudentScheduleUuid(schedule.get(0).getUuid());
            if (studentDebt.getDebtType() == StudentDebtTypeEnum.BAD_DEBT) {
                Student student =
                        studentRepository.findFirstByUuidAndStatusIn(studentDebtDTO.getStudentUuid(),
                                List.of(StudentStatusEnum.STD_IN_DEBT, StudentStatusEnum.STD_TRIAL_IN_DEBT));
                if (student == null) {
                    log.error("Student with uuid {} not found or has invalid status (none of STD_IN_DEBT/STD_TRIAL_IN_DEBT), classUuid {}",
                            studentDebtDTO.getStudentUuid(), studentDebtDTO.getClassUuid());
                    throw new BusinessException("Student is not found or not in debt!");
                }

                List<Date> debtDates = new ArrayList<>();
                Set<DayOfWeek> dayOfWeekSet = schedule.stream()
                        .sorted(Comparator.comparingInt(BaseSchedule::getWeekDay))
                        .map(c -> DayOfWeek.of(c.getWeekDay()))
                        .collect(Collectors.toSet());
                LocalDate nextScheduleDate = student.getStatusUpdatedAt().toLocalDate();
                List<DayOfWeek> sortedDayOfWeeks = DateTimeUtil.rotateDayOfWeeksToGetStartAsFirstDate(dayOfWeekSet, nextScheduleDate);
                for (int i = 0; i < studentDebtDTO.getDebtQuantity(); i++) {
                    debtDates.add(DateTimeUtil.fromICTLocalDate(nextScheduleDate));
                    int index = i % sortedDayOfWeeks.size();
                    nextScheduleDate = nextScheduleDate.with(TemporalAdjusters.next(sortedDayOfWeeks.get(index)));
                }
                studentDebt.setDebtDates(studentDebtMapper.toDebtDatesString(debtDates));
            }
        }
        studentDebtRepository.save(studentDebt);
    }

    @Override
    public List<StudentDisabledInformation> getAllDisabledStudents(UUID branchUuid, int month, UUID studentUuid) {
        YearMonth yearMonth = YearMonth.of(Year.now(DefaultConstant.DEFAULT_ICT_ZONE).getValue(), month);
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atStartOfDay();
        if (studentUuid != null) {
            return studentRepository.findById(studentUuid)
                    .filter(s -> s.getStatus() == StudentStatusEnum.STD_INACTIVE)
                    .map(s -> List.of(StudentDisabledInformation.builder()
                            .studentUuid(s.getUuid())
                            .studentValue(studentMapper.toStudentDTO(s))
                            .note(s.getNote())
                            .subNote(s.getSubNote())
                            .disabledDate(DateTimeUtil.fromICTLocalDate(s.getStatusUpdatedAt().toLocalDate()))
                            .build()))
                    .orElse(Collections.EMPTY_LIST);
        }

        return studentRepository.findAllByBranchUuidsContainingAndStatusIn(branchUuid.toString(), List.of(StudentStatusEnum.STD_INACTIVE)).stream()
                .filter(s -> !s.getStatusUpdatedAt().isBefore(startOfMonth) && !s.getStatusUpdatedAt().isAfter(endOfMonth))
                .map(s -> StudentDisabledInformation.builder()
                        .studentUuid(s.getUuid())
                        .studentValue(studentMapper.toStudentDTO(s))
                        .note(s.getNote())
                        .subNote(s.getSubNote())
                        .disabledDate(DateTimeUtil.fromICTLocalDate(s.getStatusUpdatedAt().toLocalDate()))
                        .build())
                .toList();
    }

    @Override
    public List<StudentComingDebtInformation> getAllComingDebtStudents(UUID branchUUid, int month) {
        YearMonth yearMonth = YearMonth.of(Year.now(DefaultConstant.DEFAULT_ICT_ZONE).getValue(), month);
        LocalDate localStartDate = yearMonth.atDay(1);
        LocalDate localEndDate = yearMonth.atEndOfMonth();
        Map<Pair<UUID, UUID>, List<StudentSchedule>> comingDebtScheduleMap =
                studentScheduleRepository.findAllByBranchUuidAndEndDateBetweenAndStatusIn(
                                branchUUid,
                                DateTimeUtil.fromICTLocalDate(localStartDate),
                                DateTimeUtil.fromICTLocalDate(localEndDate),
                                List.of(StudentScheduleStatusEnum.STUDENT_TRIAL,
                                        StudentScheduleStatusEnum.STUDENT_LEARNING)).stream()
                        .collect(Collectors.groupingBy(sc -> Pair.of(sc.getStudentUuid(), sc.getClassSchedule().getClassUuid()),
                                Collectors.mapping(sc -> sc, Collectors.toList())));
        List<StudentComingDebtInformation> studentComingDebtInformationList = new ArrayList<>();
        List<StudentDebt> studentDebts =
                studentDebtRepository.findAllByBranchUuidAndStatusAndStudentScheduleUuidIn(branchUUid,
                        StudentDebtStatusEnum.ACTIVE,
                        comingDebtScheduleMap.values().stream().flatMap(Collection::stream)
                                .map(StudentSchedule::getUuid)
                                .collect(Collectors.toSet()));
        comingDebtScheduleMap.forEach((pair, scheduleList) -> {
            UUID studentUuid = pair.getLeft();
            UUID classUuid = pair.getRight();
            StudentDebt studentDebt = studentDebts.stream()
                    .filter(d -> d.getStudentUuid().equals(studentUuid) && d.getClassUuid().equals(classUuid))
                    .findFirst().orElse(null);
            if (studentDebt == null || studentDebt.getDebtType() == StudentDebtTypeEnum.COMING_DEBT) {
                // all schedule of the same class has the same information, therefore get first
                StudentSchedule schedule = scheduleList.get(0);
                studentComingDebtInformationList.add(StudentComingDebtInformation.builder()
                        .studentValue(studentMapper.toStudentDTO(schedule.getStudent()))
                        .packageValue(this.getCoursePackageFromLatestInvoice(studentUuid, classUuid))
                        .classValue(classMapper.toClassDTO(schedule.getClassSchedule().getClassEntity()))
                        .debtQuantity(schedule.getRegisteredQuantity() - schedule.getCompletedQuantity())
                        .debtNote(studentDebt == null ? null : studentDebt.getNote())
                        .debtNoteUuid(studentDebt == null ? null : studentDebt.getUuid())
                        .status(schedule.getStatus())
                        .startDate(schedule.getStartDate())
                        .endDate(schedule.getEndDate())
                        .build());
            }
        });
        return studentComingDebtInformationList;
    }

    @Override
    public List<StudentDebtInformation> getAllInDebtStudents(UUID branchUUid, StudentStatusEnum debStatus) {
        Map<UUID, Student> inDebtStudentMap =
                studentRepository.findAllByBranchUuidsContainingAndStatusIn(branchUUid.toString(),
                                List.of(StudentStatusEnum.STD_IN_DEBT, StudentStatusEnum.STD_TRIAL_IN_DEBT)).stream()
                        .filter(s -> debStatus == null || s.getStatus() == debStatus)
                        .collect(Collectors.toMap(Student::getUuid, Function.identity()));
        Map<Pair<UUID, UUID>, List<StudentSchedule>> inDebtScheduleMap =
                studentScheduleRepository.findAllByStudentUuidInAndStatus(
                                inDebtStudentMap.keySet(),
                                StudentScheduleStatusEnum.STUDENT_IN_DEBT
                        ).stream()
                        .collect(Collectors.groupingBy(ss -> Pair.of(ss.getStudentUuid(), ss.getClassSchedule().getClassUuid()),
                                Collectors.mapping(ss -> ss, Collectors.toList())));
        List<StudentDebtInformation> studentDebtInformationList = new ArrayList<>();
        List<StudentDebt> studentDebts =
                studentDebtRepository.findAllByBranchUuidAndStatusAndStudentScheduleUuidIn(branchUUid,
                        StudentDebtStatusEnum.ACTIVE,
                        inDebtScheduleMap.values().stream().flatMap(Collection::stream)
                                .map(StudentSchedule::getUuid)
                                .collect(Collectors.toSet()));
        inDebtScheduleMap.forEach((pair, scheduleList) -> {
            UUID studentUuid = pair.getLeft();
            UUID classUuid = pair.getRight();
            StudentDebt studentDebt = studentDebts.stream()
                    .filter(d -> d.getStudentUuid().equals(studentUuid) && d.getClassUuid().equals(classUuid))
                    .findFirst().orElse(null);
            if (studentDebt == null || studentDebt.getDebtType() == StudentDebtTypeEnum.LEARNING_IN_DEBT) {

                StudentSchedule schedule = scheduleList.get(0);
                Student student = inDebtStudentMap.get(studentUuid);
                // all schedule of the same class has the same information, therefore get first
                studentDebtInformationList.add(StudentDebtInformation.builder()
                        .debtStatus(student.getStatus())
                        .studentValue(studentMapper.toStudentDTO(student))
                        .packageValue(this.getCoursePackageFromLatestInvoice(studentUuid, classUuid))
                        .classValue(classMapper.toClassDTO(schedule.getClassSchedule().getClassEntity()))
                        .lastCourseEndDate(DateTimeUtil.toICTLocalDate(schedule.getEndDate()).atStartOfDay())
                        .debtStartingDate(student.getStatusUpdatedAt())
                        .debtQuantity(schedule.getCompletedQuantity() - schedule.getRegisteredQuantity())
                        .debtNote(studentDebt == null ? null : studentDebt.getNote())
                        .debtNoteUuid(studentDebt == null ? null : studentDebt.getUuid())
                        .build());
            }
        });
        return studentDebtInformationList;
    }

    @Override
    public List<StudentInvoiceInformation> findStudentInvoiceDetails(UUID studentUuid,
                                                                     BaseSearchCriteria baseSearchCriteria) {
        Specification<Invoice> specs = Specification.where(InvoiceRepository.withBranchUuid(baseSearchCriteria.getBranchUuid()))
                .and(InvoiceRepository.withStudentUuid(studentUuid));

        List<StudentInvoiceInformation> results = new ArrayList<>();
        List<Invoice> invoices = invoiceRepository.findAll(specs, Sort.by(Sort.Direction.DESC, "creationDate"));
        for (Invoice invoice : invoices) {
            List<StudentClassHistory> studentClassHistories =
                    studentClassHistoryRepository.findAllByInvoiceUuid(invoice.getUuid());
            invoice.getOrders().stream()
                    .map(Order::getPackageEntity)
                    .filter(p -> p.getPackageType() == PackageTypeEnum.COURSE)
                    .findFirst().ifPresent(coursePackage -> studentClassHistories.stream()
                            .filter(sch -> sch.getUpdateType() == ScheduleUpdateTypeEnum.PAYMENT_CONTRACT)
                            .findFirst().ifPresent(invoiceHistory -> {
                                BigDecimal itemAmount = invoice.getOrders().stream()
                                        .map(Order::getPackageEntity)
                                        .filter(packageEntity -> packageEntity.getPackageType() == PackageTypeEnum.ITEM)
                                        .map(Package::getTotalPrice)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                                BigDecimal totalCourseAmount = invoice.getTotalAmount()
                                        .subtract(itemAmount)
                                        .subtract(Optional.ofNullable(invoice.getDiscountAmount()).orElse(BigDecimal.ZERO));
                                BigDecimal singlePrice = totalCourseAmount.divide(BigDecimal.valueOf(coursePackage.getQuantity()), 2,
                                        RoundingMode.HALF_UP);
                                StudentInvoiceInformation sii = new StudentInvoiceInformation(invoiceMapper.toInvoiceDTO(invoice));
                                sii.setTotalAmount(coursePackage.getTotalPrice());
                                sii.setSinglePrice(singlePrice);
                                sii.setCourseName(coursePackage.getPackageName());
                                sii.setStartDate(invoiceHistory.getStartDate());
                                sii.setEndDate(invoiceHistory.getEndDate());
                                sii.setRegisteredSessions(coursePackage.getQuantity());

                                List<StudentSchedule> schedule =
                                        studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(invoiceHistory.getClassUuid(),
                                                studentUuid, List.of(StudentScheduleStatusEnum.STUDENT_IN_DEBT));
                                if (!schedule.isEmpty()) {
                                    int inDebtQuantity =
                                            schedule.get(0).getCompletedQuantity() - schedule.get(0).getRegisteredQuantity();
                                    sii.setDebtSessions(inDebtQuantity);
                                    sii.setDebtAmount(singlePrice.multiply(BigDecimal.valueOf(inDebtQuantity)));
                                    sii.setPackageValue(packageMapper.toPackageDTO(coursePackage));
                                    sii.setClassValue(classMapper.toClassDTO(invoiceHistory.getClassEntity()));
                                    sii.setStudentValue(studentMapper.toStudentDTO(invoiceHistory.getStudent()));
                                }
                                results.add(sii);
                            }));
        }
        return results;
    }

    private PackageDTO getCoursePackageFromLatestInvoice(UUID studentUuid, UUID classUuid) {
        Invoice latestInvoice =
                invoiceRepository.findInvoicesByStudentUuidAndClassUuidOrderByCreationTimeDesc(studentUuid, classUuid).stream()
                        .findFirst().orElse(null);
        if (latestInvoice != null) {
            Optional<Order> order = latestInvoice.getOrders().stream()
                    .filter(o -> o.getClassUuid() != null)
                    .findFirst();
            return packageMapper.toPackageDTO(order.map(Order::getPackageEntity).orElse(null));
        }
        return null;
    }

    @Override
    public List<StudentBadDebtInformation> getAllBadDebtStudents(UUID branchUUid) {
        List<StudentDebtDTO> badDebtStudents =
                studentDebtMapper.toStudentDebtDTOList(studentDebtRepository.findAllByBranchUuidAndStatusAndDebtType(branchUUid,
                        StudentDebtStatusEnum.ACTIVE,
                        StudentDebtTypeEnum.BAD_DEBT));
        List<StudentBadDebtInformation> studentBadDebtInformationList = new ArrayList<>();
        badDebtStudents.forEach((debt) -> {
            UUID studentUuid = debt.getStudentUuid();
            UUID classUuid = debt.getClassUuid();
            Student student = studentRepository.findById(studentUuid).orElse(null);
            // all schedule of the same class has the same information, therefore get first
            List<StudentSchedule> scheduleList =
                    studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(classUuid, studentUuid,
                            StudentScheduleStatusEnum.belongsToClass);
            if (!scheduleList.isEmpty()) {
                StudentSchedule schedule = scheduleList.get(0);
                studentBadDebtInformationList.add(StudentBadDebtInformation.builder()
                        .studentValue(studentMapper.toStudentDTO(student))
                        .packageValue(this.getCoursePackageFromLatestInvoice(studentUuid, classUuid))
                        .classValue(classMapper.toClassDTO(schedule.getClassSchedule().getClassEntity()))
                        .debtQuantity(schedule.getCompletedQuantity() - schedule.getRegisteredQuantity())
                        .debtDates(debt.getDebtDates())
                        .debtNote(debt.getNote())
                        .debtNoteUuid(debt.getUuid())
                        .build());
            }
        });
        return studentBadDebtInformationList;
    }

    @Override
    public List<StudentClassHistoryDTO> getAllLOAStudents(UUID branchUuid, UUID studentUuid, Date loaDate) {
        Specification<StudentClassHistory> specs =
                Specification.where(StudentClassHistoryRepository.withBranchUuid(branchUuid))
                        .and(StudentClassHistoryRepository.withActiveStatus())
                        .and(StudentClassHistoryRepository.withUpdateTypes(List.of(ScheduleUpdateTypeEnum.LOA,
                                ScheduleUpdateTypeEnum.ADDITION, ScheduleUpdateTypeEnum.TRANSFER_FROM,
                                ScheduleUpdateTypeEnum.TRANSFER_TO, ScheduleUpdateTypeEnum.STUDENT_SKIP_CLASS)))
                        .and(StudentClassHistoryRepository.withStudentUuid(studentUuid))
                        .and(StudentClassHistoryRepository.withStartDate(loaDate));
        List<StudentClassHistory> loaHistories = new ArrayList<>();
        studentClassHistoryRepository.findAll(specs).stream()
                .collect(
                        Collectors.groupingBy(
                                sch -> Optional.ofNullable(sch.getInvoiceUuid())
                                        .map(UUID::toString).orElse("NONE_INVOICE")
                                        .concat(sch.getStudentUuid().toString())
                                        .concat(sch.getClassUuid().toString()),
                                Collectors.mapping(
                                        sch -> sch,
                                        Collectors.toList()
                                )
                        )
                )
                .values()
                .forEach((histories) -> histories.stream()
                        .filter(sch -> sch.getStartDate() != null)
                        .max(Comparator.comparing(StudentClassHistory::getStartDate))
                        .ifPresent(sch -> {
                            if (sch.getStudent().getStatus() != StudentStatusEnum.STD_INACTIVE
                                    && sch.getUpdateType() == ScheduleUpdateTypeEnum.LOA) {
                                loaHistories.add(sch);
                            }
                        }));
        return studentClassHistoryMapper.toStudentClassHistoryDTOList(loaHistories);
    }

    private void updateHistoryStatus(ClassScheduleHistory classScheduleHistory, ClassScheduleHistoryStatusEnum newStatus,
                                     AttendanceUpdateData data) {
        switch (newStatus) {
            case ABSENCE, LEAVE_OF_ABSENCE -> {
                classScheduleHistory.setAbsenceDate(classScheduleHistory.getScheduleDate());
                classScheduleHistory.setMakeupDate(null);
                classScheduleHistory.setMakeupTeacherUuid(null);
            }
        }
        classScheduleHistory.setHistoryStatus(newStatus);
        classScheduleHistory.setDescription(data.getNote());
    }
}
