package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface ClassScheduleMapper {

    default ClassSchedule toClassScheduleEntity(ClassScheduleDTO classScheduleDTO, Class classEntity) {
        ClassSchedule classSchedule = new ClassSchedule();
        classSchedule.setClassUuid(classEntity.getUuid());
        classSchedule.setClassroomUuid(classScheduleDTO.getClassroomUuid());
        classSchedule.setTeacherUuid(classScheduleDTO.getTeacherUuid());
        classSchedule.setTeacherTimeSlot(classScheduleDTO.getTeacherTimeSlot());
        classSchedule.setTeacherEffectiveDate(classScheduleDTO.getTeacherStartDate());
        classSchedule.setForeignTeacherUuid(classScheduleDTO.getForeignTeacherUuid());
        classSchedule.setForeignTeacherTimeSlot(classScheduleDTO.getForeignTeacherTimeSlot());
        classSchedule.setForeignTeacherEffectiveDate(classScheduleDTO.getForeignTeacherStartDate());
        classSchedule.setTeachingAssistantUuid(classScheduleDTO.getTeachingAssistantUuid());
        classSchedule.setTeachingAssistantTimeSlot(classScheduleDTO.getTeachingAssistantTimeSlot());
        classSchedule.setTeachingAssistantEffectiveDate(classScheduleDTO.getTeachingAssistantStartDate());
        classSchedule.setReviewerUuid(classScheduleDTO.getReviewerUuid());
        classSchedule.setReviewerEffectiveDate(classScheduleDTO.getReviewerStartDate());
        classSchedule.setTimeSlot(classScheduleDTO.getTimeSlot());
        classSchedule.setWeekDay(classScheduleDTO.getDayOfWeek().getValue());
        classSchedule.setStartDate(Optional.ofNullable(classScheduleDTO.getStartDate()).orElse(classEntity.getStartDate()));
        classSchedule.setEndDate(Optional.ofNullable(classScheduleDTO.getEndDate()).orElse(classEntity.getEndDate()));
        classSchedule.setStatus(classScheduleDTO.getStatus());
        classSchedule.setDescription(classSchedule.getDescription());
        return classSchedule;
    }

    default List<ClassSchedule> toClassScheduleEntities(List<ClassScheduleDTO> classScheduleDTOList,
                                                        Class classEntity) {
        if (classScheduleDTOList == null || classScheduleDTOList.isEmpty()) {
            return new ArrayList<>();
        }
        return classScheduleDTOList.stream().map(scheduleDTO -> toClassScheduleEntity(scheduleDTO, classEntity)).collect(Collectors.toList());
    }

    default List<ClassScheduleDTO> toAllActiveClassScheduleDTOList(List<ClassSchedule> classSchedules) {
        return this.toClassScheduleDTOList(classSchedules, List.of(ClassStatusEnum.ACTIVE));
    }

    default List<ClassScheduleDTO> toClassScheduleDTOList(List<ClassSchedule> classSchedules,
                                                          List<ClassStatusEnum> statuses) {
        return classSchedules != null ? classSchedules.stream()
                .collect(Collectors.groupingBy(
                        ClassSchedule::getWeekDay,
                        Collectors.mapping(cs -> cs, Collectors.filtering(cs -> cs.getStatus() != null,
                                Collectors.minBy(Comparator.comparing(cs -> cs.getStatus().ordinal())))
                        )
                ))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(x -> statuses == null || statuses.contains(x.getStatus()))
                .map(this::toClassScheduleDTO)
                .toList()
                : new ArrayList<>();
    }

    default ClassScheduleDTO toClassScheduleDTO(ClassSchedule classSchedule) {
        ClassScheduleDTO classScheduleDTO = new ClassScheduleDTO();
        classScheduleDTO.setUuid(classSchedule.getUuid());
        classScheduleDTO.setClassUuid(classSchedule.getClassEntity().getUuid());
        classScheduleDTO.setStartDate(classSchedule.getStartDate());
        classScheduleDTO.setEndDate(classSchedule.getEndDate());
        classScheduleDTO.setClassName(classSchedule.getClassEntity().getClassName());
        classScheduleDTO.setClassroomUuid(classSchedule.getClassroomUuid());
        classScheduleDTO.setClassroomName(classSchedule.getClassroom().getClassroomName());
        classScheduleDTO.setClassroomType(classSchedule.getClassroom().getClassroomType());
        classScheduleDTO.setTeacherUuid(classSchedule.getTeacherUuid());
        classScheduleDTO.setTeacherName(classSchedule.getTeacher().getNiceName());
        classScheduleDTO.setTeacherColor(classSchedule.getTeacher().getTeacherScheduleColor());
        classScheduleDTO.setTeacherTimeSlot(classSchedule.getTeacherTimeSlot());
        classScheduleDTO.setTeacherStartDate(classSchedule.getTeacherEffectiveDate());
        if (classSchedule.getForeignTeacherUuid() != null) {
            classScheduleDTO.setForeignTeacherUuid(classSchedule.getForeignTeacherUuid());
            classScheduleDTO.setForeignTeacherName(Optional.ofNullable(classSchedule.getForeignTeacher()).map(
                    Teacher::getNiceName
            ).orElse(""));
            classScheduleDTO.setForeignTeacherTimeSlot(classSchedule.getForeignTeacherTimeSlot());
            classScheduleDTO.setForeignTeacherStartDate(classSchedule.getForeignTeacherEffectiveDate());
        }
        if (classSchedule.getTeachingAssistantUuid() != null) {
            classScheduleDTO.setTeachingAssistantUuid(classSchedule.getTeachingAssistantUuid());
            classScheduleDTO.setTeachingAssistantName(Optional.ofNullable(classSchedule.getTeachingAssistant()).map(
                    Teacher::getNiceName
            ).orElse(""));
            classScheduleDTO.setTeachingAssistantTimeSlot(classSchedule.getTeachingAssistantTimeSlot());
            classScheduleDTO.setTeachingAssistantStartDate(classSchedule.getTeachingAssistantEffectiveDate());
        }
        if (classSchedule.getReviewerUuid() != null) {
            classScheduleDTO.setReviewerUuid(classSchedule.getReviewerUuid());
            classScheduleDTO.setReviewerName(Optional.ofNullable(classSchedule.getReviewer()).map(
                    Teacher::getNiceName
            ).orElse(""));
            classScheduleDTO.setReviewerStartDate(classSchedule.getReviewerEffectiveDate());
        }
        classScheduleDTO.setTimeSlot(classSchedule.getTimeSlot());
        classScheduleDTO.setDayOfWeek(DayOfWeek.of(classSchedule.getWeekDay()));
        classScheduleDTO.setDescription(classSchedule.getDescription());
        classScheduleDTO.setStatus(classSchedule.getStatus());
        classScheduleDTO.setLastUpdatedDate(DateTimeUtil.fromICTLocalDate(classSchedule.getUpdatedAt().toLocalDate()));
        return classScheduleDTO;
    }

    default ClassScheduleDTO toClassScheduleDTOMinimalData(ClassSchedule classSchedule) {
        ClassScheduleDTO classScheduleDTO = new ClassScheduleDTO();
        classScheduleDTO.setUuid(classSchedule.getUuid());
        classScheduleDTO.setClassroomUuid(classSchedule.getClassroomUuid());
        classScheduleDTO.setTeacherUuid(classSchedule.getTeacherUuid());
        classScheduleDTO.setForeignTeacherUuid(classSchedule.getForeignTeacherUuid());
        classScheduleDTO.setTeachingAssistantUuid(classSchedule.getTeachingAssistantUuid());
        classScheduleDTO.setReviewerUuid(classSchedule.getReviewerUuid());
        classScheduleDTO.setTimeSlot(classSchedule.getTimeSlot());
        classScheduleDTO.setDayOfWeek(DayOfWeek.of(classSchedule.getWeekDay()));
        return classScheduleDTO;
    }
}
