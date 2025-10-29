package brk.mgmt.service.services;

import brk.mgmt.common.intf.adapter.ClassScheduleAdapter;
import brk.mgmt.common.intf.adapter.ClassScheduleHistoryAdapter;
import brk.mgmt.common.intf.adapter.StudentScheduleAdapter;
import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.util.DateTimeUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Log4j2
@Service
@EnableScheduling
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScheduleService {
    final ClassScheduleHistoryAdapter classScheduleHistoryAdapter;
    final ClassScheduleAdapter classScheduleAdapter;
    final StudentScheduleAdapter studentScheduleAdapter;

    private static final int NO_LONGER_THAN_WEEKS = 36;

    @Scheduled(cron = "0 0 0 * * *")
    public void renewExpiringSchedule() {
        final Instant start = Instant.now();
        try {
            // ignore classes with status = ON_HOLD
            List<UUID> onHoldClassScheduleUuids = classScheduleAdapter.findOnHoldClassScheduleUuids();
            List<StudentScheduleDTO> schedule = studentScheduleAdapter.getAllActiveSchedule(new Date()).stream()
                    .filter(ss -> !onHoldClassScheduleUuids.contains(ss.getClassScheduleUuid()))
                    .toList();
            // loop each schedule to create new history data, it might take time...
            schedule.forEach(s -> {
                Date scheduleDate = DateTimeUtil.fromICTLocalDate(LocalDate.now()
                        .with(TemporalAdjusters.nextOrSame(DayOfWeek.of(s.getWeekDay())))
                        .plusWeeks(1));
                // check for data in next 1 week
                if (classScheduleHistoryAdapter.isClassScheduleExpiring(s.getStudentUuid(), s.getClassScheduleUuid(), scheduleDate)) {
                    log.info("Schedule with studentUuid {} and class {} on {} is expiring, start to generate new histories because it's still active...", s.getStudentUuid(), s.getClassName(), scheduleDate.toString());
                    s.setStartDate(scheduleDate);
                    classScheduleHistoryAdapter.createClassHistoriesAsync(s.getClassScheduleUuid(), s);
                }
            });
        } catch (Exception e) {
            log.warn("Could not renew expiring schedule job!", e);
        }
        log.info("Completed renew expiring schedule, duration time: {}", Duration.between(start, Instant.now()));
    }

    @Scheduled(cron = "0 30 0 * * *")
    public void addMissingSchedule() {
        final Instant start = Instant.now();
        try {
            Date startDate = DateTimeUtil.fromICTLocalDate(LocalDate.now().minusWeeks(4));
            // ignore classes with status = ON_HOLD
            List<UUID> onHoldClassScheduleUuids = classScheduleAdapter.findOnHoldClassScheduleUuids();
            List<StudentScheduleDTO> schedule = studentScheduleAdapter.getAllActiveSchedule(startDate).stream()
                    .filter(ss -> !onHoldClassScheduleUuids.contains(ss.getClassScheduleUuid()))
                    .toList();
            schedule.forEach(s -> {
                DayOfWeek dayOfWeek = DayOfWeek.of(s.getWeekDay());
                LocalDate nextScheduleDate =
                        DateTimeUtil.toICTLocalDate(startDate).with(TemporalAdjusters.nextOrSame(dayOfWeek));
                for (int i = 0; i < 5; i++) {
                    Date scheduleDate = DateTimeUtil.fromICTLocalDate(nextScheduleDate);
                    if (classScheduleHistoryAdapter.isClassScheduleExpiring(s.getStudentUuid(),
                            s.getClassScheduleUuid(), scheduleDate)) {
                        classScheduleHistoryAdapter.createNewClassHistory(s.getClassScheduleUuid(),
                                s, null, scheduleDate);
                    }
                    nextScheduleDate = nextScheduleDate.plusWeeks(1);
                }
            });
        } catch (Exception e) {
            log.warn("Could not add missing schedule!", e);
        }
        log.info("Completed to add missing schedule, duration time: {}", Duration.between(start, Instant.now()));
    }


    public void renewAllInDebtSchedule() {
        final Instant start = Instant.now();
        try {
            // ignore classes with status = ON_HOLD
            List<UUID> onHoldClassScheduleUuids = classScheduleAdapter.findOnHoldClassScheduleUuids();
            List<StudentScheduleDTO> schedule = studentScheduleAdapter.getAllActiveSchedule(
                            DateTimeUtil.fromICTLocalDate(LocalDate.now().minusWeeks(NO_LONGER_THAN_WEEKS))).stream()
                    .filter(ss -> !onHoldClassScheduleUuids.contains(ss.getClassScheduleUuid()))
                    .toList();
            this.renewScheduleFromLastActivatedHistory(schedule);
        } catch (Exception e) {
            log.warn("Could not renew in debt schedule job!", e);
        }
        log.info("Completed renew in debt schedule, duration time: {}", Duration.between(start, Instant.now()));
    }

    public void renewStudentSchedule(UUID classUuid, UUID studentUuid) {
        final Instant start = Instant.now();
        try {
            List<StudentScheduleDTO> schedule = studentScheduleAdapter.findStudentsByClassUuid(classUuid).stream()
                    .filter(ss -> ss.getStudentUuid().equals(studentUuid))
                    .toList();
            this.renewScheduleFromLastActivatedHistory(schedule);
        } catch (Exception e) {
            log.warn("Could not renew in debt schedule job!", e);
        }
        log.info("Completed renew schedule of student {} in class {}, duration time: {}", studentUuid, classUuid,
                Duration.between(start,
                        Instant.now()));
    }

    private void renewScheduleFromLastActivatedHistory(List<StudentScheduleDTO> schedule) {
        // loop each schedule to create new history data, it might take time...
        schedule.forEach(s -> {
            ClassScheduleHistoryDTO classScheduleHistory =
                    classScheduleHistoryAdapter.findLastScheduleHistory(s.getStudentUuid(),
                            s.getClassScheduleUuid());
            if (classScheduleHistory != null) {
                Date scheduleDate = DateTimeUtil.fromICTLocalDate(DateTimeUtil.toICTLocalDate(classScheduleHistory.getScheduleDate()).plusWeeks(1));
                // check for data in next 1 week
                if (classScheduleHistoryAdapter.isClassScheduleExpiring(s.getStudentUuid(), s.getClassScheduleUuid(), scheduleDate)) {
                    log.info("Schedule with studentUuid {} and class {} on {} is missing, start to " +
                            "generate new histories because it's still active...", s.getStudentUuid(), s.getClassName(), scheduleDate.toString());
                    s.setStartDate(scheduleDate);
                    classScheduleHistoryAdapter.createClassHistoriesAsync(s.getClassScheduleUuid(), s, NO_LONGER_THAN_WEEKS);
                }
            }
        });
    }
}
