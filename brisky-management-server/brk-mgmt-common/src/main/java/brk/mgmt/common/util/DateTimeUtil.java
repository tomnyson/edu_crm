package brk.mgmt.common.util;

import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.HolidayDTO;
import lombok.experimental.UtilityClass;
import omnibox.springframework.restinterface.constants.DefaultConstant;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@UtilityClass
public class DateTimeUtil {
    public Date renewEndDate(Date endDate, List<ClassScheduleDTO> classScheduleList) {
        Set<DayOfWeek> dayOfWeekSet = classScheduleList.stream()
                .map(ClassScheduleDTO::getDayOfWeek)
                .collect(Collectors.toSet());
        // count 2 here to include endDate & new endDate after renewed
        return getPotentialEndDateFrom(endDate, 2, dayOfWeekSet);
    }

    public Date getPotentialEndDateFrom(Date startDate, int totalCount, Set<DayOfWeek> dayOfWeekSet) {
        if (!dayOfWeekSet.isEmpty()) {
            LocalDate localStartDate = DateTimeUtil.toICTLocalDate(startDate);
            List<DayOfWeek> sortedDayOfWeeks = rotateDayOfWeeksToGetStartAsFirstDate(dayOfWeekSet, localStartDate);
            localStartDate = localStartDate.with(TemporalAdjusters.nextOrSame(sortedDayOfWeeks.get(0)));
            // localStartDate is counted as the 1st day, so ignore 1 count
            LocalDate localEndDate = getLocalEndDate(totalCount - 1, sortedDayOfWeeks, localStartDate);
            return fromICTLocalDate(localEndDate);
        }
        return startDate;
    }

    public List<DayOfWeek> rotateDayOfWeeksToGetStartAsFirstDate(Set<DayOfWeek> dayOfWeekSet, LocalDate startDate) {
        List<DayOfWeek> sortedDayOfWeeks = dayOfWeekSet.stream()
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .collect(Collectors.toList());
        int distance = 0;
        for (DayOfWeek dayOfWeek : sortedDayOfWeeks) {
            if (startDate.getDayOfWeek().getValue() <= dayOfWeek.getValue()) {
                distance = sortedDayOfWeeks.size() - sortedDayOfWeeks.indexOf(dayOfWeek);
                break;
            }
        }

        // rotate to always get localStartDate as 1st index
        Collections.rotate(sortedDayOfWeeks, distance);
        return sortedDayOfWeeks;
    }

    private LocalDate getLocalEndDate(int totalCount, List<DayOfWeek> sortedDayOfWeeks, LocalDate localStartDate) {
        int totalCountPerWeek = sortedDayOfWeeks.size();
        int totalWeeks = totalCount / totalCountPerWeek;
        int oddCount = Math.abs(totalCount % totalCountPerWeek);
        LocalDate localEndDate = localStartDate.plusWeeks(totalWeeks);
        if (oddCount > 0) {
            if (totalCount > 0) {
                DayOfWeek endDayOfWeek = sortedDayOfWeeks.get(oddCount);
                localEndDate = localEndDate.with(TemporalAdjusters.next(endDayOfWeek));
            }
            // in case of negative totalCount, get date from the past
            else {
                DayOfWeek endDayOfWeek = sortedDayOfWeeks.get(sortedDayOfWeeks.size() - oddCount);
                localEndDate = localEndDate.with(TemporalAdjusters.previous(endDayOfWeek));
            }
        }
        return localEndDate;
    }

    public LocalDate toICTLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(DefaultConstant.DEFAULT_ICT_ZONE).toLocalDate();
    }

    public Date fromICTLocalDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return Date.from(localDate.atStartOfDay(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
    }

    public Date atStartOfDay(Date date) {
        if (date == null) {
            return null;
        }
        return fromICTLocalDate(toICTLocalDate(date));
    }

    public List<LocalDateTime> getDistinctDateTimeList(List<HolidayDTO> holidayList) {
        Set<LocalDateTime> holidaySet = holidayList
                .stream()
                .map(h -> {
                    LocalDate localStartDate = DateTimeUtil.toICTLocalDate(h.getStartDate());
                    LocalDate localEndExclusiveDate = DateTimeUtil.toICTLocalDate(h.getEndDate()).plusDays(1);
                    return localStartDate.datesUntil(localEndExclusiveDate).toList();
                })
                .flatMap(Collection::stream)
                .map(LocalDate::atStartOfDay)
                .collect(Collectors.toSet());
        return holidaySet.stream()
                .sorted(Comparator.comparing(x -> x))
                .toList();
    }
}
