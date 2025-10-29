package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassScheduleHistoryDTO;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.model.admin.AttendanceHistoryInformation;
import brk.mgmt.common.intf.model.student.StudentAttendanceInformation;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {UserMapper.class})
public interface ClassScheduleHistoryMapper {

    @Mapping(target = "studentName", source = "classScheduleHistory.student.niceName")
    @Mapping(target = "parent", source = "classScheduleHistory.student.parent")
    @Mapping(target = "isClassScheduleActive", expression = "java(hasActive(classScheduleHistory))")
    ClassScheduleHistoryDTO toClassHistoryDTO(ClassScheduleHistory classScheduleHistory);

    List<ClassScheduleHistoryDTO> toClassHistories(List<ClassScheduleHistory> classScheduleHistories);

    @Mapping(target = "historyUuid", source = "uuid")
    @Mapping(target = "studentName", source = "classScheduleHistory.student.niceName")
    @Mapping(target = "teacherName", source = "classScheduleHistory.classSchedule.teacher.niceName")
    @Mapping(target = "className", source = "classScheduleHistory.classSchedule.classEntity.className")
    @Mapping(target = "classroomName", source = "classScheduleHistory.classSchedule.classroom.classroomName")
    @Mapping(target = "weekDay", source = "classScheduleHistory.classSchedule.weekDay")
    @Mapping(target = "timeSlot", source = "classScheduleHistory.classSchedule.timeSlot")
    @Mapping(target = "isClassScheduleActive", expression = "java(hasActive(classScheduleHistory))")
    @Mapping(target = "status", source = "historyStatus")
    AttendanceHistoryInformation toAttendanceHistory(ClassScheduleHistory classScheduleHistory);

    List<AttendanceHistoryInformation> toAttendanceHistories(List<ClassScheduleHistory> classHistories);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "makeupTeacherUuid", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "classSchedule", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "studentSchedule", ignore = true)
    ClassScheduleHistory toClassHistoryEntity(ClassScheduleHistoryDTO classScheduleHistoryDTO);

    @Mapping(target = "studentName", source = "classScheduleHistory.student.niceName")
    @Mapping(target = "timeSlot", source = "classScheduleHistory.classSchedule.timeSlot")
    @Mapping(target = "weekDay", source = "classScheduleHistory.classSchedule.weekDay")
    StudentAttendanceInformation toStudentAttendanceHistory(ClassScheduleHistory classScheduleHistory);

    List<StudentAttendanceInformation> toStudentAttendanceHistories(List<ClassScheduleHistory> classScheduleHistory);

    default boolean hasActive(ClassScheduleHistory history) {
        return history.getClassSchedule().getStatus() == ClassStatusEnum.ACTIVE;
    }
}
