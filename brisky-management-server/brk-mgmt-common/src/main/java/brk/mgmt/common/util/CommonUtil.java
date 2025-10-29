package brk.mgmt.common.util;

import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;

@UtilityClass
public class CommonUtil {
    public StudentStatusEnum convertToStudentStatus(StudentScheduleStatusEnum studentScheduleStatus) {
        if (studentScheduleStatus == null) {
            return StudentStatusEnum.STD_NEW;
        }
        switch (studentScheduleStatus) {
            case STUDENT_LEARNING -> {
                return StudentStatusEnum.STD_ACTIVE;
            }
            case STUDENT_IN_DEBT -> {
                return StudentStatusEnum.STD_IN_DEBT;
            }
            case STUDENT_TRIAL -> {
                return StudentStatusEnum.STD_TRIAL;
            }
            case STUDENT_LEAVE_OF_ABSENCE -> {
                return StudentStatusEnum.STD_LOA;
            }
            case STUDENT_INACTIVE -> {
                return StudentStatusEnum.STD_INACTIVE;
            }
            default -> {
                return null;
            }
        }
    }

    public String trailingFirstZero(String number) {
        if (StringUtils.isBlank(number)) {
            return null;
        }
        return StringUtils.deleteWhitespace(number).replaceFirst("^0+(?!$)", "");
    }

    public int countActiveSessionsBetweenDates(Set<DayOfWeek> dayOfWeekSet, List<HolidayDTO> holidayDTOList,
                                               LocalDate startDate, LocalDate endDate) {
        List<LocalDateTime> holidays = DateTimeUtil.getDistinctDateTimeList(holidayDTOList);
        int totalScheduleDays = 0;
        List<DayOfWeek> sortedDayOfWeeks =
                DateTimeUtil.rotateDayOfWeeksToGetStartAsFirstDate(dayOfWeekSet, startDate);
        LocalDate scheduleDate = startDate;
        for (int i = 0; i < 5; i++) {
            for (DayOfWeek dayOfWeek : sortedDayOfWeeks) {
                scheduleDate = scheduleDate.with(TemporalAdjusters.nextOrSame(dayOfWeek));
                if (scheduleDate.isAfter(endDate)) {
                    break;
                }
                final LocalDateTime scheduleDateTime = scheduleDate.atStartOfDay();
                if (holidays.stream().noneMatch(holiday -> holiday.isEqual(scheduleDateTime))) {
                    totalScheduleDays++;
                }
            }
        }
        return totalScheduleDays;
    }

    public static boolean isTeacher(Authentication authentication) {
        List<UserRoleEnum> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(UserRoleEnum::of)
                .toList();
        return roles.stream().anyMatch(UserRoleEnum::isTeacher);
    }

    public static boolean isAdmin(Authentication authentication) {
        List<UserRoleEnum> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(UserRoleEnum::of)
                .toList();
        return roles.stream().anyMatch(UserRoleEnum::isAdmin);
    }
}
