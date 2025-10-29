package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.AdminStatisticsAdapter;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.invoices.InvoiceStatusEnum;
import brk.mgmt.common.intf.enums.invoices.PackageTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.model.admin.InvoiceInformation;
import brk.mgmt.common.intf.model.admin.statistics.ActualClassRevenueInformation;
import brk.mgmt.common.intf.model.admin.statistics.ActualClassStudentRevenueInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassFinancialReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportDetails;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.ClassReportSearchCriteria;
import brk.mgmt.common.intf.model.admin.statistics.ClassStudentFinancialInformation;
import brk.mgmt.common.intf.model.admin.statistics.FinanceReportSearchCriteria;
import brk.mgmt.common.intf.model.admin.statistics.FinancialSummary;
import brk.mgmt.common.intf.model.admin.statistics.InvoiceReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.RevenueStatRequest;
import brk.mgmt.common.intf.model.admin.statistics.StudentReportInformation;
import brk.mgmt.common.intf.model.admin.statistics.StudentStatRequest;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.Holiday;
import brk.mgmt.persistence.jpa.entity.Invoice;
import brk.mgmt.persistence.jpa.entity.Order;
import brk.mgmt.persistence.jpa.entity.Package;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.repository.ClassRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleHistoryRepository;
import brk.mgmt.persistence.jpa.repository.ClassScheduleRepository;
import brk.mgmt.persistence.jpa.repository.HolidayRepository;
import brk.mgmt.persistence.jpa.repository.InvoiceRepository;
import brk.mgmt.persistence.jpa.repository.StudentClassHistoryRepository;
import brk.mgmt.persistence.jpa.repository.StudentDebtRepository;
import brk.mgmt.persistence.jpa.repository.StudentRepository;
import brk.mgmt.persistence.jpa.repository.StudentScheduleRepository;
import brk.mgmt.persistence.mapper.ClassMapper;
import brk.mgmt.persistence.mapper.HolidayMapper;
import brk.mgmt.persistence.mapper.InstallmentMapper;
import brk.mgmt.persistence.mapper.InvoiceMapper;
import brk.mgmt.persistence.mapper.PackageMapper;
import brk.mgmt.persistence.mapper.StudentMapper;
import brk.mgmt.persistence.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import omnibox.springframework.restinterface.exceptions.BusinessException;
import omnibox.springframework.security.AppSecurityContext;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminStatisticsAdapterImpl implements AdminStatisticsAdapter {
    StudentRepository studentRepository;
    StudentMapper studentMapper;

    InvoiceRepository invoiceRepository;
    InvoiceMapper invoiceMapper;

    HolidayRepository holidayRepository;
    HolidayMapper holidayMapper;

    ClassRepository classRepository;
    ClassScheduleRepository classScheduleRepository;
    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    StudentScheduleRepository studentScheduleRepository;
    StudentClassHistoryRepository studentClassHistoryRepository;
    StudentDebtRepository studentDebtRepository;

    ClassMapper classMapper;
    PackageMapper packageMapper;
    InstallmentMapper installmentMapper;
    UserMapper userMapper;

    @Override
    public List<StudentDTO> findStudentsBy(UUID branchId, StudentStatRequest studentStatRequest) {
        Set<StudentStatusEnum> statusEnums = studentStatRequest.getStudentStatuses();
        LocalDateTime from = studentStatRequest.getFrom().toInstant().atZone(DefaultConstant.DEFAULT_ICT_ZONE).toLocalDateTime();
        LocalDateTime to = studentStatRequest.getTo().toInstant().atZone(DefaultConstant.DEFAULT_ICT_ZONE).toLocalDateTime();
        return studentMapper.toStudentDTOList(studentRepository.findAllByBranchUuidsContainingAndStatusInAndStatusUpdatedAtBetween(branchId.toString(), statusEnums, from, to));
    }

    @Override
    public List<InvoiceInformation> findCompletedPaymentsBy(UUID branchId, RevenueStatRequest request) {
        Date startDate = DateTimeUtil.atStartOfDay(request.getFrom());
        Date endDate = DateTimeUtil.atStartOfDay(request.getTo());
        return invoiceRepository.findAllByDesBranchUuidAndStatusNotAndCreationDateBetween(branchId,
                        InvoiceStatusEnum.ACTIVE,
                        startDate,
                        endDate
                ).stream()
                .map(i -> invoiceMapper.toInvoiceDetails(i, null, userMapper, studentMapper, classMapper, packageMapper,
                        installmentMapper))
                .toList();
    }

    @Override
    public List<ClassReportInformation> getClassReports(UUID branchId, ClassReportSearchCriteria criteria) {
//        boolean isTeacher = CommonUtil.isTeacher(AppSecurityContext.getAuthentication());
//        UUID userUuid = AppSecurityContext.getUserUuid();
        List<UUID> activeScheduleUuids = classScheduleRepository.findAllActiveScheduleUuidsByBranchUuid(branchId);
        Map<Pair<UUID, String>, List<ClassScheduleHistory>> historiesBySchedule =
                classScheduleHistoryRepository.findAllByClassScheduleUuidInAndScheduleDateBetweenAndHistoryStatusNot(activeScheduleUuids,
                                criteria.getFrom(), criteria.getTo(), ClassScheduleHistoryStatusEnum.ABORTED)
                        .stream()
                        // TODO check later: wrong teacher filter
//                        .filter(csh -> !isTeacher || csh.getTeacher().getUuid().equals(userUuid))
                        .collect(Collectors.groupingBy(
                                h -> Pair.of(h.getClassSchedule().getClassUuid(),
                                        h.getClassSchedule().getClassEntity().getClassName()),
                                Collectors.mapping(h -> h, Collectors.toList()
                                )));

        List<ClassReportInformation> reports = new ArrayList<>();
        historiesBySchedule.forEach((classInfo, histories) -> {
            Map<ClassScheduleHistoryStatusEnum, List<ClassScheduleHistory>> historiesByStatus = histories.stream()
                    .collect(Collectors.groupingBy(
                            ClassScheduleHistory::getHistoryStatus,
                            Collectors.mapping(ch -> ch, Collectors.toList())
                    ));
            int totalSessions = histories.parallelStream()
                    .collect(
                            Collectors.toMap(
                                    csh -> Pair.of(csh.getStudentUuid(), csh.getScheduleDate()),
                                    Function.identity(),
                                    (csh1, csh2) -> csh1
                            )
                    )
                    .values().size();
            int totalStudents =
                    histories.stream().map(ClassScheduleHistory::getStudentUuid).collect(Collectors.toSet()).size();
            int checkedInQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.CHECKED_IN)).orElse(new ArrayList<>()).size();
            int absenceQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.ABSENCE)).orElse(new ArrayList<>()).size();
            int madeUpQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED)).orElse(new ArrayList<>()).size();
            int makeUpUncompletedQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.MAKE_UP_UNCOMPLETED)).orElse(new ArrayList<>()).size();
            int loaQuantity =
                    Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.LEAVE_OF_ABSENCE)).orElse(new ArrayList<>()).size();
            reports.add(ClassReportInformation.builder()
                    .classUuid(classInfo.getLeft())
                    .className(classInfo.getRight())
                    .totalStudents(totalStudents)
                    .totalSessions(totalSessions)
                    .completedQuantity(checkedInQuantity)
                    .absenceQuantity(absenceQuantity)
                    .madeUpQuantity(madeUpQuantity)
                    .madeUpUncompletedQuantity(makeUpUncompletedQuantity)
                    .loaQuantity(loaQuantity)
                    .build());
        });

        return reports;
    }

    @Override
    public List<InvoiceReportInformation> getInvoiceReports(UUID branchId, UUID classUuid) {
        YearMonth now = YearMonth.now();
        List<InvoiceReportInformation> reports = new ArrayList<>();
        Specification<StudentClassHistory> specs =
                Specification.where(StudentClassHistoryRepository.withBranchUuid(branchId))
                        .and(StudentClassHistoryRepository.withClassUuid(classUuid))
                        .and(StudentClassHistoryRepository.withUpdateType(ScheduleUpdateTypeEnum.PAYMENT_CONTRACT));
        for (int i = 1; i <= 12; i++) {
            Date startOfMonth = DateTimeUtil.fromICTLocalDate(now.withMonth(i).atDay(1));
            Date endOfMonth = DateTimeUtil.fromICTLocalDate(now.withMonth(i).atEndOfMonth());
            Specification<StudentClassHistory> specificationByMonth = specs
                    .and(StudentClassHistoryRepository.withEndDateBetween(startOfMonth, endOfMonth));
            List<StudentClassHistory> invoiceHistories = studentClassHistoryRepository.findAll(specificationByMonth);

            List<StudentClassHistory> endedInvoicesInMonth = invoiceHistories.stream()
                    .filter(h -> !h.getEndDate().before(startOfMonth) && !h.getEndDate().after(endOfMonth))
                    .toList();
            int terminatedQuantity = 0;
            int inDebtQuantity = 0;
            int badDebtQuantity = 0;
            int renewQuantity = 0;
            for (StudentClassHistory history : endedInvoicesInMonth) {
                if (this.isHistoryValid(history)) {
                    List<StudentSchedule> schedule = studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(
                            history.getClassUuid(),
                            history.getStudentUuid(),
                            StudentScheduleStatusEnum.belongsToClass
                    );
                    if (schedule.isEmpty()) {
                        terminatedQuantity++;
                    } else if (schedule.stream().anyMatch(ss -> ss.getStatus() == StudentScheduleStatusEnum.STUDENT_IN_DEBT)) {
                        if (studentDebtRepository.existsByClassUuidAndStudentUuidAndDebtTypeAndStatus(
                                history.getClassUuid(),
                                history.getStudentUuid(),
                                StudentDebtTypeEnum.BAD_DEBT,
                                StudentDebtStatusEnum.ACTIVE)) {
                            badDebtQuantity++;
                        } else {
                            inDebtQuantity++;
                        }
                    }
                    if (studentClassHistoryRepository.existsByClassUuidAndStudentUuidAndUpdateTypeAndStartDateGreaterThanEqual(
                            history.getClassUuid(),
                            history.getStudentUuid(),
                            ScheduleUpdateTypeEnum.PAYMENT_CONTRACT,
                            history.getEndDate()
                    )) {
                        renewQuantity++;
                    }
                }
            }
            reports.add(InvoiceReportInformation.builder()
                    .month(i)
                    .totalEndedInvoices(endedInvoicesInMonth.size())
                    .renewQuantity(renewQuantity)
                    .inDebtQuantity(inDebtQuantity)
                    .terminatedQuantity(terminatedQuantity)
                    .badDebtQuantity(badDebtQuantity)
                    .build());
        }

        return reports;
    }

    private boolean isHistoryValid(StudentClassHistory history) {
        boolean invoiceExists =
                history.getInvoiceUuid() != null && invoiceRepository.existsById(history.getInvoiceUuid());
        Date startDate = history.getStartDate();
        Date endDate = history.getEndDate();
        return invoiceExists && startDate != null && endDate != null && startDate.before(endDate);
    }

    @Override
    public List<ActualClassRevenueInformation> getActualRevenueStatistics(UUID branchId, Integer month, Integer year) {
        YearMonth yearMonth = year == null ? YearMonth.now() : YearMonth.of(year, 1);
        if (month != null) {
            yearMonth = yearMonth.withMonth(month);
        }
        LocalDate startOfMonth = yearMonth.atDay(1);
        LocalDate endOfMonth = yearMonth.atEndOfMonth();
        List<Pair<LocalDate, LocalDate>> weeks = this.getCurrentWeeksInMonth(yearMonth);

        Map<Pair<UUID, String>, Map<UUID, StudentSchedule>> studentScheduleMapByClassUuid =
                this.getStudentScheduleMapByBranchUuid(branchId, null);

        List<ActualClassRevenueInformation> revenueInformation = new ArrayList<>();
        studentScheduleMapByClassUuid.forEach((classInfo, studentScheduleMap) -> {
            UUID classUuid = classInfo.getKey();
            String className = classInfo.getValue();
            List<Invoice> invoices =
                    invoiceRepository.findInvoicesByStudentUuidInAndClassUuidOrderByCreationTimeDesc(studentScheduleMap.keySet().stream().toList(),
                            classUuid);
            List<ActualClassRevenueInformation.Revenue> classWeeklyRevenue = new ArrayList<>();
            weeks.forEach(week -> classWeeklyRevenue.add(ActualClassRevenueInformation.Revenue.builder()
                    .from(DateTimeUtil.fromICTLocalDate(week.getLeft()))
                    .to(DateTimeUtil.fromICTLocalDate(week.getRight()))
                    .amount(new BigDecimal(0))
                    .build()));
            List<ActualClassStudentRevenueInformation> classStudentRevenue = new ArrayList<>();
            Map<UUID, BigDecimal> studentRevenue = new HashMap<>();
            for (Map.Entry<UUID, StudentSchedule> entry : studentScheduleMap.entrySet()) {
                UUID studentUuid = entry.getKey();
                StudentSchedule schedule = entry.getValue();
                studentRevenue.put(studentUuid, BigDecimal.ZERO);
                List<ClassScheduleHistory> consumedHistories = this.removeDuplicatedHistories(
                        classScheduleHistoryRepository.findAllByStudentUuidAndActiveClassAndHistoryStatusInAndBetween(
                                studentUuid,
                                classUuid,
                                ClassScheduleHistoryStatusEnum.feeStates,
                                DateTimeUtil.fromICTLocalDate(startOfMonth),
                                DateTimeUtil.fromICTLocalDate(endOfMonth)
                        ));
                List<Invoice> studentInvoices = invoices.stream()
                        .filter(i -> i.getStudentUuid().equals(studentUuid))
                        .toList();
                if (!studentInvoices.isEmpty()) {
                    Map<Invoice, Pair<Date, Date>> invoiceMapByDateRange = this.getInvoiceMapByDateRange(schedule,
                            studentInvoices);
                    int remainingSessions = schedule.getRegisteredQuantity() - schedule.getCompletedQuantity();
                    classWeeklyRevenue.forEach(r -> {
                        List<ClassScheduleHistory> consumedSessionsInWeek = consumedHistories.stream()
                                .filter(h -> !h.getScheduleDate().before(r.getFrom()) && !h.getScheduleDate().after(r.getTo()))
                                .toList();
                        long uncountedSessions = consumedSessionsInWeek.size();
                        BigDecimal lastPrice = null;
                        for (Map.Entry<Invoice, Pair<Date, Date>> invoiceEntry : invoiceMapByDateRange.entrySet()) {
                            Invoice targetInvoice = invoiceEntry.getKey();
                            Pair<Date, Date> dateRange = invoiceEntry.getValue();
                            // skip in debt student
                            if (remainingSessions > 0) {
                                BigDecimal singlePrice = lastPrice = this.getActualSinglePrice(targetInvoice);
                                // skip invalid date range
                                if (dateRange.getLeft() == null || !dateRange.getLeft().after(r.getTo())) {
                                    Date from = dateRange.getLeft() == null || dateRange.getLeft().before(r.getFrom()) ?
                                            r.getFrom() : dateRange.getLeft();
                                    Date to = dateRange.getRight() == null || dateRange.getRight().after(r.getTo()) ?
                                            r.getTo() : dateRange.getRight();
                                    long consumedSessions = consumedSessionsInWeek.stream()
                                            .filter(h -> !h.getScheduleDate().before(from) && !h.getScheduleDate().after(to))
                                            .count();
                                    uncountedSessions -= consumedSessions;
                                    BigDecimal countedPrice = singlePrice.multiply(BigDecimal.valueOf(consumedSessions));
                                    r.setAmount(r.getAmount().add(countedPrice));
                                    studentRevenue.put(studentUuid,
                                            studentRevenue.get(studentUuid).add(countedPrice));
                                }
                            }
                        }
                        if (uncountedSessions > 0) {
                            BigDecimal uncountedAmount =
                                    Optional.ofNullable(lastPrice).orElse(BigDecimal.ZERO).multiply(BigDecimal.valueOf(uncountedSessions));
                            r.setAmount(r.getAmount().add(uncountedAmount));
                            studentRevenue.put(studentUuid,
                                    studentRevenue.get(studentUuid).add(uncountedAmount));
                        }
                    });
                    BigDecimal latestSinglePrice = remainingSessions > 0 ?
                            this.getActualSinglePrice(studentInvoices.get(0))
                            : BigDecimal.ZERO;
                    classStudentRevenue.add(ActualClassStudentRevenueInformation.builder()
                            .studentUuid(studentUuid)
                            .studentName(schedule.getStudent().getNiceName())
                            // this is the price of latest invoice (active)
                            .singlePrice(latestSinglePrice)
                            .consumedSessions(consumedHistories.size())
                            .remainingSessions(Math.max(remainingSessions, 0))
                            .debtSessions(Math.abs(Math.min(remainingSessions, 0)))
                            .revenue(studentRevenue.get(studentUuid))
                            .build());
                }
            }
            revenueInformation.add(ActualClassRevenueInformation.builder()
                    .classUuid(classUuid)
                    .className(className)
                    .revenue(classWeeklyRevenue)
                    .classStudentRevenue(classStudentRevenue)
                    .build());
        });
        return revenueInformation;
    }

    private List<Pair<LocalDate, LocalDate>> getCurrentWeeksInMonth(YearMonth yearMonth) {
        LocalDate startOfMonth = yearMonth.atDay(1);
        LocalDate endOfMonth = yearMonth.atEndOfMonth();
        List<Pair<LocalDate, LocalDate>> weeks = new ArrayList<>();
        // 1 month has maximum 5 weeks
        for (int i = 0; i < 5; i++) {
            LocalDate week = startOfMonth.with(ChronoField.ALIGNED_WEEK_OF_MONTH, i + 1);
            LocalDate startOfWeek = week.with(DayOfWeek.MONDAY);
            LocalDate endOfWeek = startOfWeek.plusDays(6);
            weeks.add(Pair.of(
                            startOfWeek.getMonthValue() != yearMonth.getMonthValue() ? startOfMonth : startOfWeek,
                            endOfWeek.getMonthValue() != yearMonth.getMonthValue() ? endOfMonth : endOfWeek
                    )
            );
        }
        return weeks;
    }

    @Override
    public ClassReportDetails getClassReportDetails(UUID branchId, UUID classUuid,
                                                    ClassReportSearchCriteria criteria) {
        Class classEntity = classRepository.findById(classUuid).orElse(null);
        if (classEntity == null || !classEntity.getBranchUuid().equals(branchId)) {
            throw new BusinessException("Class not found!");
        }
        this.checkValidityOfAuthUser(classEntity);

        Map<Pair<UUID, String>, List<ClassScheduleHistory>> historiesBySchedule =
                classScheduleHistoryRepository.findAllByScheduleDateBetweenAndClassUuid(criteria.getFrom(),
                                criteria.getTo(), classUuid)
                        .stream()
                        .collect(Collectors.groupingBy(
                                h -> Pair.of(h.getStudentUuid(), h.getStudent().getNiceName()),
                                Collectors.mapping(h -> h, Collectors.toList()
                                )));

        List<StudentReportInformation> reports = new ArrayList<>();
        historiesBySchedule.forEach((studentInfo, histories) -> {
            Map<ClassScheduleHistoryStatusEnum, List<ClassScheduleHistory>> historiesByStatus = histories.stream()
                    .collect(Collectors.groupingBy(
                            ClassScheduleHistory::getHistoryStatus,
                            Collectors.mapping(ch -> ch, Collectors.toList())
                    ));
            int totalSessions = histories.parallelStream()
                    .collect(
                            Collectors.toMap(
                                    csh -> Pair.of(csh.getStudentUuid(), csh.getScheduleDate()),
                                    Function.identity(),
                                    (csh1, csh2) -> csh1
                            )
                    )
                    .values().size();
            int checkedInQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.CHECKED_IN)).orElse(new ArrayList<>()).size();
            int absenceQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.ABSENCE)).orElse(new ArrayList<>()).size();
            int madeUpQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED)).orElse(new ArrayList<>()).size();
            int makeUpUncompletedQuantity = Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.MAKE_UP_UNCOMPLETED)).orElse(new ArrayList<>()).size();
            int loaQuantity =
                    Optional.ofNullable(historiesByStatus.get(ClassScheduleHistoryStatusEnum.LEAVE_OF_ABSENCE)).orElse(new ArrayList<>()).size();
            reports.add(StudentReportInformation.builder()
                    .studentUuid(studentInfo.getLeft())
                    .studentName(studentInfo.getRight())
                    .totalSessions(totalSessions)
                    .completedQuantity(checkedInQuantity)
                    .absenceQuantity(absenceQuantity)
                    .madeUpQuantity(madeUpQuantity)
                    .madeUpUncompletedQuantity(makeUpUncompletedQuantity)
                    .loaQuantity(loaQuantity)
                    .build());
        });

        return ClassReportDetails.builder()
                .classUuid(classEntity.getUuid())
                .className(classEntity.getClassName())
                .studentReports(reports)
                .build();
    }

    /**
     * To validate if user has rights to do actions on specific class
     *
     * @param classEntity
     */
    private void checkValidityOfAuthUser(Class classEntity) {
        List<UUID> teacherUuidsBelongToClass = classEntity.getSchedule().stream()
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

    @Override
    public List<ClassFinancialReportInformation> getFinanceReports(UUID branchId,
                                                                   FinanceReportSearchCriteria financeReportSearchCriteria) {
        Map<Pair<UUID, String>, Map<UUID, StudentSchedule>> studentScheduleMapByClassUuid =
                this.getStudentScheduleMapByBranchUuid(branchId, null);
        List<ClassFinancialReportInformation> reportInformation = new ArrayList<>();
        studentScheduleMapByClassUuid.forEach((classInfo, studentScheduleMap) -> {
            UUID classUuid = classInfo.getKey();
            String className = classInfo.getValue();
            List<ClassStudentFinancialInformation> studentReportInformation = new ArrayList<>();
            List<Invoice> invoices =
                    invoiceRepository.findInvoicesByStudentUuidInAndClassUuidOrderByCreationTimeDesc(studentScheduleMap.keySet().stream().toList(),
                            classUuid);
            int totalActiveSessions = 0;
            BigDecimal totalSessionAmount = new BigDecimal(0);
            for (Map.Entry<UUID, StudentSchedule> entry : studentScheduleMap.entrySet()) {
                UUID studentUuid = entry.getKey();
                StudentSchedule schedule = entry.getValue();
                // active invoice is the latest one (descending sort by creation date)
                Invoice activeInvoice = invoices.stream()
                        .filter(i -> i.getStudentUuid().equals(studentUuid))
                        .findFirst().orElse(null);
                int activeSessions = schedule.getRegisteredQuantity() - schedule.getCompletedQuantity();
                totalActiveSessions += activeSessions;
                BigDecimal singlePrice = this.getActualSinglePrice(activeInvoice);
                BigDecimal sessionAmount = activeSessions > 0
                        ? singlePrice.multiply(BigDecimal.valueOf(activeSessions))
                        : BigDecimal.ZERO;
                totalSessionAmount = totalSessionAmount.add(sessionAmount);
                studentReportInformation.add(ClassStudentFinancialInformation.builder()
                        .studentUuid(studentUuid)
                        .studentValue(studentMapper.toStudentDTO(schedule.getStudent()))
                        .activeSessions(activeSessions)
                        .sessionAmount(sessionAmount)
                        .activeInvoiceUuid(activeInvoice != null ? activeInvoice.getUuid() : null)
                        .build());
            }
            reportInformation.add(ClassFinancialReportInformation.builder()
                    .classUuid(classUuid)
                    .className(className)
                    .totalActiveSessions(totalActiveSessions)
                    .totalSessionAmount(totalSessionAmount)
                    .classStudentFinancialDetails(studentReportInformation)
                    .build());
        });
        return reportInformation;
    }

    @Override
    public List<FinancialSummary> getFinancialSummary(UUID branchId, UUID requestedClassUuid) {
        List<Integer> months = IntStream.rangeClosed(1, YearMonth.now().getMonthValue()).boxed().toList();
        LocalDate startDate = YearMonth.now().withMonth(months.get(0)).atDay(1);
        LocalDate endDate = YearMonth.now().withMonth(months.get(months.size() - 1)).atEndOfMonth();
        Map<Pair<UUID, String>, Map<UUID, StudentSchedule>> studentScheduleMapByClassUuid =
                this.getStudentScheduleMapByBranchUuid(branchId, requestedClassUuid);

        List<FinancialSummary> summaries = new ArrayList<>();
        studentScheduleMapByClassUuid.forEach((classInfo, studentScheduleMap) -> {
            UUID classUuid = classInfo.getKey();
            String className = classInfo.getValue();
            List<Invoice> invoices =
                    invoiceRepository.findInvoicesByStudentUuidInAndClassUuidOrderByCreationTimeDesc(studentScheduleMap.keySet().stream().toList(),
                            classUuid);
            List<FinancialSummary.Details> details = new ArrayList<>();
            months.forEach(month -> details.add(FinancialSummary.Details.builder()
                    .expectedRevenue(new BigDecimal(0))
                    .actualRevenue(new BigDecimal(0))
                    .month(month)
                    .build()));
            for (Map.Entry<UUID, StudentSchedule> entry : studentScheduleMap.entrySet()) {
                UUID studentUuid = entry.getKey();
                StudentSchedule schedule = entry.getValue();
                List<Invoice> studentInvoices = invoices.stream()
                        .filter(i -> i.getStudentUuid().equals(studentUuid))
                        .toList();
                Map<Invoice, Pair<Date, Date>> invoiceMapByDateRange = this.getInvoiceMapByDateRange(schedule,
                        studentInvoices);
                List<ClassScheduleHistory> consumedHistories = this.removeDuplicatedHistories(
                        classScheduleHistoryRepository.findAllByStudentUuidAndActiveClassAndHistoryStatusInAndBetween(
                                studentUuid,
                                classUuid,
                                ClassScheduleHistoryStatusEnum.feeStates,
                                DateTimeUtil.fromICTLocalDate(startDate),
                                DateTimeUtil.fromICTLocalDate(endDate)
                        ));
                details.forEach(detail -> {
                    YearMonth ym = YearMonth.now().withMonth(detail.getMonth());
                    Date startOfMonth = DateTimeUtil.fromICTLocalDate(ym.atDay(1));
                    Date endOfMonth = DateTimeUtil.fromICTLocalDate(ym.atEndOfMonth());
                    int remainingSessions = schedule.getRegisteredQuantity() - schedule.getCompletedQuantity();
                    List<ClassScheduleHistory> consumedSessionsInMonth = consumedHistories.stream()
                            .filter(h -> !h.getScheduleDate().before(startOfMonth) && !h.getScheduleDate().after(endOfMonth))
                            .toList();
                    long uncountedSessions = consumedSessionsInMonth.size();
                    int uncountedActiveSessions =
                            this.countActiveSessionsOfClassInDateRange(schedule.getClassSchedule().getClassEntity(),
                                    startOfMonth, endOfMonth);
                    BigDecimal lastPrice = null;
                    for (Map.Entry<Invoice, Pair<Date, Date>> invoiceEntry : invoiceMapByDateRange.entrySet()) {
                        Pair<Date, Date> dateRange = invoiceEntry.getValue();
                        // skip in debt student
                        if (remainingSessions > 0) {
                            BigDecimal singlePrice = lastPrice = this.getActualSinglePrice(invoiceEntry.getKey());
                            // skip invalid date range
                            if (dateRange.getLeft() == null || !dateRange.getLeft().after(endOfMonth)) {
                                Date from = dateRange.getLeft() == null || dateRange.getLeft().before(startOfMonth) ?
                                        startOfMonth : dateRange.getLeft();
                                Date to = dateRange.getRight() == null || dateRange.getRight().after(endOfMonth) ?
                                        endOfMonth : dateRange.getRight();
                                long consumedSessions = consumedSessionsInMonth.stream()
                                        .filter(h -> !h.getScheduleDate().before(from) && !h.getScheduleDate().after(to))
                                        .count();
                                uncountedSessions -= consumedSessions;
                                detail.setActualRevenue(detail.getActualRevenue().add(singlePrice.multiply(new BigDecimal(consumedSessions))));
                                int activeSessions =
                                        this.countActiveSessionsOfClassInDateRange(schedule.getClassSchedule().getClassEntity(), from, to);
                                uncountedActiveSessions -= activeSessions;
                                detail.setExpectedRevenue(detail.getExpectedRevenue().add(singlePrice.multiply(new BigDecimal(activeSessions))));
                            }
                        }
                    }
                    if (uncountedSessions > 0) {
                        detail.setActualRevenue(detail.getActualRevenue().add(
                                Optional.ofNullable(lastPrice).orElse(BigDecimal.ZERO).multiply(BigDecimal.valueOf(uncountedSessions)))
                        );
                    }
                    if (uncountedActiveSessions > 0) {
                        detail.setExpectedRevenue(detail.getExpectedRevenue().add(
                                Optional.ofNullable(lastPrice).orElse(BigDecimal.ZERO).multiply(BigDecimal.valueOf(uncountedActiveSessions))
                        ));
                    }
                });
            }
            summaries.add(FinancialSummary.builder()
                    .classUuid(classUuid)
                    .className(className)
                    .details(details)
                    .build());
        });
        return summaries;
    }

    private List<ClassScheduleHistory> removeDuplicatedHistories(List<ClassScheduleHistory> historyList) {
        return new ArrayList<>(historyList.stream()
                .collect(Collectors.toMap(h -> h.getStudentUuid().toString()
                                .concat(h.getClassSchedule().getClassUuid().toString())
                                .concat(h.getScheduleDate().toString()),
                        Function.identity(),
                        (csh1, csh2) -> csh1)
                )
                .values());
    }

    private Map<Pair<UUID, String>, Map<UUID, StudentSchedule>> getStudentScheduleMapByBranchUuid(UUID branchUuid,
                                                                                                  UUID classUuid) {
        return studentScheduleRepository.findAllByBranchUuidAndStatusIn(branchUuid,
                        StudentScheduleStatusEnum.belongsToClass).stream()
                .filter(ss -> classUuid == null || classUuid.equals(ss.getClassSchedule().getClassUuid()))
                .collect(Collectors.groupingBy(ss -> Pair.of(ss.getClassSchedule().getClassUuid(),
                                ss.getClassSchedule().getClassEntity().getClassName()),
                        Collectors.toMap(StudentSchedule::getStudentUuid,
                                Function.identity(),
                                (sc1, sc2) -> sc1
                        ))
                );
    }

    private int countActiveSessionsOfClassInDateRange(Class classEntity, Date startDate, Date endDate) {
        Set<DayOfWeek> dayOfWeekSet = classEntity.getSchedule().stream()
                .map(ClassSchedule::getWeekDay)
                .map(DayOfWeek::of)
                .collect(Collectors.toCollection(TreeSet::new));
        List<Holiday> holidayList = holidayRepository.findAllByEndDateBetweenAndStatusAndExcludedClassUuidsNotContains(
                startDate,
                endDate,
                HolidayStatusEnum.ACTIVE,
                classEntity.getUuid().toString());
        return CommonUtil.countActiveSessionsBetweenDates(dayOfWeekSet,
                holidayMapper.toHolidayDTOList(holidayList),
                DateTimeUtil.toICTLocalDate(startDate),
                DateTimeUtil.toICTLocalDate(endDate));
    }

    /**
     * Get invoice with date range between [dateA-dateC]: [dateA-dateB]<=>Invoice1 & [dateB-dateC]<=>Invoice2
     *
     * @param schedule
     * @param invoices
     * @return
     */
    private Map<Invoice, Pair<Date, Date>> getInvoiceMapByDateRange(StudentSchedule schedule,
                                                                    List<Invoice> invoices) {
        List<UUID> invoiceUuids = invoices.stream().map(Invoice::getUuid).toList();
        List<StudentClassHistory> histories =
                studentClassHistoryRepository.findAllByInvoiceUuidInAndStudentUuidAndUpdateTypeOrderByStartDateAsc(
                        invoiceUuids,
                        schedule.getStudentUuid(),
                        ScheduleUpdateTypeEnum.PAYMENT_CONTRACT
                );
        Map<Invoice, Pair<Date, Date>> invoiceMapByDateRange = new HashMap<>();
        invoices.forEach(invoice -> histories.stream().filter(h -> h.getInvoiceUuid().equals(invoice.getUuid())).findFirst()
                .ifPresent(invoiceHistory -> {
                    int historyIndex = histories.indexOf(invoiceHistory);
                    invoiceMapByDateRange.put(invoice,
                            Pair.of(
                                    // startDate of invoice
                                    invoiceHistory.getStartDate(),
                                    // endDate of invoice <-> get by startDate of next invoice
                                    // null if selected invoice is the latest one
                                    historyIndex == histories.size() - 1 ? null : histories.get(historyIndex + 1).getStartDate()));
                }));
        return invoiceMapByDateRange;
    }

    private BigDecimal getActualSinglePrice(Invoice invoice) {
        if (invoice == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal itemAmount = invoice.getOrders().stream()
                .map(Order::getPackageEntity)
                .filter(packageEntity -> packageEntity.getPackageType() == PackageTypeEnum.ITEM)
                .map(Package::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCourseAmount = invoice.getTotalAmount()
                .subtract(itemAmount)
                .subtract(Optional.ofNullable(invoice.getDiscountAmount()).orElse(BigDecimal.ZERO));
        int totalQuantity = invoice.getOrders().stream()
                .map(Order::getPackageEntity)
                .filter(packageEntity -> packageEntity.getPackageType() == PackageTypeEnum.COURSE)
                .findFirst()
                .map(Package::getQuantity)
                .orElse(1);
        return totalCourseAmount.divide(BigDecimal.valueOf(totalQuantity), 2, RoundingMode.HALF_UP);
    }
}
