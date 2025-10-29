package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.ClassScheduleHistoryAdapter;
import brk.mgmt.common.intf.adapter.StudentAdapter;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.model.admin.MakeUpClassRequest;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.common.util.HistoryStateTransitionUtil;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.Holiday;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.repository.ClassScheduleHistoryRepository;
import brk.mgmt.persistence.jpa.repository.HolidayRepository;
import brk.mgmt.persistence.jpa.repository.StudentScheduleRepository;
import brk.mgmt.persistence.mapper.ClassScheduleHistoryMapper;
import brk.mgmt.persistence.mapper.ClassScheduleMapper;
import brk.mgmt.persistence.mapper.HolidayMapper;
import jakarta.persistence.NoResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClassScheduleHistoryAdapterImpl implements ClassScheduleHistoryAdapter {
    public static final int CLASS_DEFAULT_WEEKS_PERIOD = 4;

    StudentAdapter studentAdapter;

    HolidayRepository holidayRepository;
    HolidayMapper holidayMapper;

    ClassScheduleHistoryRepository classScheduleHistoryRepository;
    ClassScheduleHistoryMapper classScheduleHistoryMapper;

    StudentScheduleRepository studentScheduleRepository;

    ClassScheduleMapper classScheduleMapper;

    @Override
    public void createClassHistoriesAsync(UUID classScheduleUuid, StudentScheduleDTO studentSchedule) {
        this.createClassHistoriesAsync(classScheduleUuid, studentSchedule, CLASS_DEFAULT_WEEKS_PERIOD);
    }

    @Async
    @Override
    public void createClassHistoriesAsync(UUID classScheduleUuid, StudentScheduleDTO studentSchedule,
                                          int numberOfWeeks) {
        log.info("Start to create class histories async of classScheduleUuid {} / studentUuid {} / period: {} weeks",
                classScheduleUuid, studentSchedule.getStudentUuid(), numberOfWeeks);

        Date next1Year = DateTimeUtil.fromICTLocalDate(DateTimeUtil.toICTLocalDate(studentSchedule.getStartDate()).plusYears(1));
        Set<LocalDate> holidays = holidayRepository.findAllByEndDateBetweenAndStatus(studentSchedule.getStartDate(),
                        next1Year,
                        HolidayStatusEnum.ACTIVE)
                .stream()
                .map(h -> {
                    LocalDate startDate = DateTimeUtil.toICTLocalDate(h.getStartDate());
                    LocalDate endExclusiveDate = DateTimeUtil.toICTLocalDate(h.getEndDate()).plusDays(1);
                    return startDate.datesUntil(endExclusiveDate).toList();
                })
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        List<ClassScheduleHistory> classHistories = new ArrayList<>();
        DayOfWeek dayOfWeek = DayOfWeek.of(studentSchedule.getWeekDay());
        LocalDate nextScheduleDate = DateTimeUtil.toICTLocalDate(studentSchedule.getStartDate()).with(TemporalAdjusters.nextOrSame(dayOfWeek));
        for (int i = 0; i < numberOfWeeks; i++) {
            ClassScheduleHistory newClassScheduleHistory = new ClassScheduleHistory();
            newClassScheduleHistory.setClassScheduleUuid(classScheduleUuid);
            newClassScheduleHistory.setStudentUuid(studentSchedule.getStudentUuid());
            newClassScheduleHistory.setStudentScheduleUuid(studentSchedule.getUuid());
            newClassScheduleHistory.setScheduleDate(DateTimeUtil.fromICTLocalDate(nextScheduleDate));

            final LocalDate scheduleDate = nextScheduleDate;
            if (holidays.stream().anyMatch(holiday -> holiday.atStartOfDay().isEqual(scheduleDate.atStartOfDay()))) {
                newClassScheduleHistory.setHistoryStatus(ClassScheduleHistoryStatusEnum.ABORTED);
            } else {
                newClassScheduleHistory.setHistoryStatus(ClassScheduleHistoryStatusEnum.ACTIVE);
            }

            classHistories.add(newClassScheduleHistory);
            nextScheduleDate = nextScheduleDate.plusWeeks(1);
        }
        classScheduleHistoryRepository.saveAll(classHistories);
    }

    @Override
    public void createNewClassHistory(UUID classScheduleUuid, StudentScheduleDTO schedule, UUID historyUuid, Date scheduleDate) {
        ClassScheduleHistory newClassScheduleHistory = new ClassScheduleHistory();
        newClassScheduleHistory.setClassScheduleUuid(classScheduleUuid);
        newClassScheduleHistory.setStudentUuid(schedule.getStudentUuid());
        newClassScheduleHistory.setStudentScheduleUuid(schedule.getUuid());
        newClassScheduleHistory.setScheduleDate(scheduleDate);
        newClassScheduleHistory.setHistoryStatus(ClassScheduleHistoryStatusEnum.ACTIVE);
        newClassScheduleHistory.setOriginHistoryUuid(historyUuid);
        classScheduleHistoryRepository.save(newClassScheduleHistory);
    }

    @Async
    @Override
    public CompletableFuture<List<UUID>> updateClassHistoriesAsync(boolean includePastDates) {
        return CompletableFuture.completedFuture(includePastDates ? this.updateAllClassHistories() : this.updateClassHistoriesFromCurrentDate());
    }

    private List<UUID> updateClassHistoriesFromCurrentDate() {
        LocalDate currentLocalDate = DateTimeUtil.toICTLocalDate(new Date());
        Date currentDate = DateTimeUtil.fromICTLocalDate(currentLocalDate);
        Date next1Year = DateTimeUtil.fromICTLocalDate(currentLocalDate.plusYears(1));
        // reset histories from current date to next 1 year
        List<ClassScheduleHistory> abortedHistories =
                classScheduleHistoryRepository.findAllByScheduleDateBetweenAndHistoryStatusIn(currentDate,
                        next1Year, List.of(ClassScheduleHistoryStatusEnum.ABORTED));
        log.info("Found {} ABORTED schedule from {} to {}", abortedHistories.size(), currentDate, next1Year);
        List<Holiday> holidayList = holidayRepository.findAllByEndDateBetweenAndStatus(currentDate,
                next1Year,
                HolidayStatusEnum.ACTIVE);
        log.info("Found {} holidays with ACTIVE status from {} to {}", holidayList.size(), currentDate, next1Year);

        return this.updateClassHistories(abortedHistories, holidayList);
    }

    private List<UUID> updateAllClassHistories() {
        List<ClassScheduleHistory> abortedHistories =
                classScheduleHistoryRepository.findAllByHistoryStatus(ClassScheduleHistoryStatusEnum.ABORTED);
        log.info("Found {} ABORTED schedule", abortedHistories.size());
        List<Holiday> holidayList = holidayRepository.findAllByStatus(HolidayStatusEnum.ACTIVE);
        log.info("Found {} holidays with ACTIVE status", holidayList.size());

        return this.updateClassHistories(abortedHistories, holidayList);
    }

    private List<UUID> updateClassHistories(List<ClassScheduleHistory> abortedHistories,
                                            List<Holiday> holidayList) {
        Set<UUID> excludedClassUuids = holidayList.stream()
                .map(h -> holidayMapper.toExcludedClassUuids(h.getExcludedClassUuids()))
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        // re-enable (aborted) future histories
        abortedHistories.parallelStream()
                .filter(h -> !excludedClassUuids.contains(h.getClassSchedule().getClassUuid()))
                .forEach(h -> h.setHistoryStatus(ClassScheduleHistoryStatusEnum.ACTIVE));
        classScheduleHistoryRepository.saveAll(abortedHistories);

        List<LocalDateTime> holidays = DateTimeUtil.getDistinctDateTimeList(holidayMapper.toHolidayDTOList(holidayList));
        Date startDate = Date.from(holidays.get(0).atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
        Date endDate = Date.from(holidays.get(holidays.size() - 1).toLocalDate()
                .atTime(LocalTime.MAX).atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
        List<ClassScheduleHistory> historiesByRange = excludedClassUuids.isEmpty()
                ? classScheduleHistoryRepository.findAllByScheduleDateBetween(startDate, endDate)
                : classScheduleHistoryRepository.findAllByScheduleDateBetweenAndClassUuidNotIn(startDate, endDate,
                excludedClassUuids);

        // update histories
        List<ClassScheduleHistory> historiesToUpdate = historiesByRange.stream()
                .filter(h -> holidays.contains(DateTimeUtil.toICTLocalDate(h.getScheduleDate()).atStartOfDay()))
                .toList();
        log.info("Found {} schedule within holidays from {} to {}", historiesToUpdate.size(), startDate, endDate);
        Map<ClassScheduleHistoryStatusEnum, List<ClassScheduleHistory>> historiesByStatus =
                historiesToUpdate.stream().collect(Collectors.groupingBy(ClassScheduleHistory::getHistoryStatus,
                        Collectors.mapping(h -> h, Collectors.toList())));
        historiesByStatus.forEach(this::abortHistoriesAndRecalculateStudentSessions);
        return historiesToUpdate.stream().map(ClassScheduleHistory::getStudentUuid).distinct().toList();
    }

    private void abortHistoriesAndRecalculateStudentSessions(ClassScheduleHistoryStatusEnum status,
                                                             List<ClassScheduleHistory> histories) {
        histories.forEach(h -> h.setHistoryStatus(ClassScheduleHistoryStatusEnum.ABORTED));
        classScheduleHistoryRepository.saveAll(histories);

        // in case of students already made attendances
        if (ClassScheduleHistoryStatusEnum.feeStates.contains(status)) {
            histories.forEach(history -> {
                List<StudentSchedule> studentSchedule =
                        studentScheduleRepository.findAllByClassUuidAndStudentUuidAndStatusIn(history.getClassSchedule().getClassUuid(),
                                history.getStudentUuid(), StudentScheduleStatusEnum.belongsToClass);
                if (studentSchedule != null && !studentSchedule.isEmpty()) {
                    for (StudentSchedule schedule : studentSchedule) {
                        int registeredSessions = schedule.getRegisteredQuantity();
                        schedule.setCompletedQuantity(schedule.getCompletedQuantity() - 1);
                        if (registeredSessions > schedule.getCompletedQuantity()) {
                            schedule.setStatus(StudentScheduleStatusEnum.STUDENT_LEARNING);
                        } else if (registeredSessions == schedule.getCompletedQuantity()) {
                            schedule.setStatus(StudentScheduleStatusEnum.STUDENT_COMPLETED);
                        } else {
                            schedule.setStatus(StudentScheduleStatusEnum.STUDENT_IN_DEBT);
                        }
                    }
                    studentScheduleRepository.saveAll(studentSchedule);
                    studentAdapter.updateStudentStatusAndNote(history.getStudentUuid(),
                            CommonUtil.convertToStudentStatus(studentSchedule.get(0).getStatus()), null);
                }
            });
        }
    }

    @Async
    @Override
    public void removeClassHistoriesAsync(UUID classScheduleUuid, UUID studentUuid, Date fromDate) {
        List<ClassScheduleHistory> classHistories =
                classScheduleHistoryRepository.findAllByClassScheduleUuidAndStudentUuidAndScheduleDateGreaterThanEqual(classScheduleUuid,
                        studentUuid,
                        fromDate);
        classScheduleHistoryRepository.deleteAll(classHistories);
    }

    @Override
    public void updateStudentMakeUpClass(UUID historyUuid, MakeUpClassRequest makeUpClassRequest) {
        ClassScheduleHistory makeUpHistory = findClassHistory(historyUuid);
        ClassScheduleHistoryStatusEnum oldStatus = makeUpHistory.getHistoryStatus();
        ClassScheduleHistoryStatusEnum newStatus = makeUpClassRequest.getStatus();
        List<StudentSchedule> studentSchedule =
                IterableUtils.toList(studentScheduleRepository.saveAll(getStudentScheduleListToUpdate(makeUpHistory, oldStatus,
                        newStatus)));
        if (!studentSchedule.isEmpty()) {
            studentAdapter.updateStudentStatusAndNote(makeUpHistory.getStudentUuid(),
                    CommonUtil.convertToStudentStatus(studentSchedule.get(0).getStatus()), null);
        }
        makeUpHistory.setHistoryStatus(newStatus);
        if (newStatus == ClassScheduleHistoryStatusEnum.MAKE_UP_COMPLETED) {
            makeUpHistory.setMakeupDate(makeUpClassRequest.getScheduleDate());
            makeUpHistory.setMakeupTeacherUuid(makeUpClassRequest.getTeacherUuid());
            log.info("Class with historyUuid {} has completed makeup", historyUuid);
        }
        makeUpHistory.setDescription(makeUpClassRequest.getNote());
        classScheduleHistoryRepository.save(makeUpHistory);
    }

    @Override
    public void updateStudentMakeUpNote(UUID historyUuid, MakeUpClassRequest makeUpClassRequest) {
        ClassScheduleHistory makeUpHistory = findClassHistory(historyUuid);
        makeUpHistory.setDescription(makeUpClassRequest.getNote());
        classScheduleHistoryRepository.save(makeUpHistory);
    }

    @Override
    public void revertStudentMakeUpClass(UUID historyUuid) {
        ClassScheduleHistory makeUpHistory = findClassHistory(historyUuid);
        ClassScheduleHistoryStatusEnum oldStatus = makeUpHistory.getHistoryStatus();
        ClassScheduleHistoryStatusEnum newStatus = ClassScheduleHistoryStatusEnum.ABSENCE;
        List<StudentSchedule> studentSchedule =
                IterableUtils.toList(studentScheduleRepository.saveAll(getStudentScheduleListToUpdate(makeUpHistory, oldStatus,
                        newStatus)));
        if (!studentSchedule.isEmpty()) {
            studentAdapter.updateStudentStatusAndNote(makeUpHistory.getStudentUuid(),
                    CommonUtil.convertToStudentStatus(studentSchedule.get(0).getStatus()), null);
        }
        makeUpHistory.setHistoryStatus(ClassScheduleHistoryStatusEnum.ABSENCE);
        makeUpHistory.setMakeupDate(null);
        makeUpHistory.setMakeupTeacherUuid(null);
        makeUpHistory.setDescription(null);
        classScheduleHistoryRepository.save(makeUpHistory);
    }

    @Override
    public boolean isClassScheduleExpiring(UUID studentUuid, UUID classScheduleUuid, Date scheduleDate) {
        return !classScheduleHistoryRepository.existsByStudentUuidAndClassScheduleUuidAndScheduleDate(studentUuid, classScheduleUuid, scheduleDate);
    }

    private ClassScheduleHistory findClassHistory(UUID historyUuid) {
        ClassScheduleHistory makeUpHistory = classScheduleHistoryRepository.findById(historyUuid).orElse(null);
        if (makeUpHistory == null || !ClassScheduleHistoryStatusEnum.makeUpAndAbsenceStates.contains(makeUpHistory.getHistoryStatus())) {
            log.error("Cannot find makeup history for historyUuid {}!", historyUuid);
            throw new NoResultException("No makeup available!");
        }
        return makeUpHistory;
    }

    private List<StudentSchedule> getStudentScheduleListToUpdate(ClassScheduleHistory history, ClassScheduleHistoryStatusEnum oldStatus,
                                                                 ClassScheduleHistoryStatusEnum newStatus) {
        log.info("[StudentMakeUpClass] studentUuid: {}", history.getStudentUuid());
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
                    log.info("[StudentMakeUpClass]  endDate before update: {}",
                            dateFormatter.format(schedule.getEndDate()));
                    schedule.setEndDate(DateTimeUtil.renewEndDate(schedule.getEndDate(), classScheduleMapper.toAllActiveClassScheduleDTOList(classScheduleList)));
                    log.info("[StudentMakeUpClass] endDate after updated: {}",
                            dateFormatter.format(schedule.getEndDate()));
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
    public ClassScheduleHistoryDTO findLastScheduleHistory(UUID studentUuid, UUID classScheduleUuid) {
        return classScheduleHistoryMapper.toClassHistoryDTO(
                classScheduleHistoryRepository.findFirstByClassScheduleUuidAndStudentUuidOrderByScheduleDateDesc(classScheduleUuid,
                        studentUuid));
    }
}
