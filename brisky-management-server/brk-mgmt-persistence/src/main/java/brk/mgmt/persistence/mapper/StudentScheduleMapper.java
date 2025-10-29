package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassScheduleDTO;
import brk.mgmt.common.intf.dto.StudentScheduleDTO;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.model.student.StudentClassRequest;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.Date;
import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {UserMapper.class})
public interface StudentScheduleMapper {

    default StudentSchedule toNewStudentScheduleEntity(StudentClassRequest studentClassRequest,
                                                       ClassScheduleDTO classSchedule, Date endDate) {
        StudentSchedule studentSchedule = new StudentSchedule();
        studentSchedule.setStudentUuid(studentClassRequest.getStudentUuid());
        studentSchedule.setStatus(studentClassRequest.getStatus());
        if (studentClassRequest.getStartDate() != null) {
            studentSchedule.setStartDate(studentClassRequest.getStartDate());
        }
        studentSchedule.setEndDate(endDate);
        studentSchedule.setDescription(studentClassRequest.getNote());
        studentSchedule.setClassScheduleUuid(classSchedule.getUuid());
        studentSchedule.setTeacherUuid(classSchedule.getTeacherUuid());
        studentSchedule.setClassroomUuid(classSchedule.getClassroomUuid());
        studentSchedule.setTimeSlot(classSchedule.getTimeSlot());
        studentSchedule.setWeekDay(classSchedule.getDayOfWeek().getValue());
        if (studentClassRequest.getStatus() != null && studentClassRequest.getStatus() == StudentScheduleStatusEnum.STUDENT_TRIAL) {
            // trial students will get 2 sessions by default
            studentSchedule.setRegisteredQuantity(2);
        } else {
            int alreadyRegisteredSessions = studentSchedule.getRegisteredQuantity();
            studentSchedule.setRegisteredQuantity(alreadyRegisteredSessions + studentClassRequest.getNumberOfSessions());
        }
        return studentSchedule;
    }

    @Mapping(target = "classroomName", source = "studentSchedule.classroom.classroomName")
    @Mapping(target = "classroomType", source = "studentSchedule.classroom.classroomType")
    @Mapping(target = "studentName", source = "studentSchedule.student.niceName")
    @Mapping(target = "birthday", source = "studentSchedule.student.birthday")
    @Mapping(target = "teacherName", source = "studentSchedule.teacher.niceName")
    @Mapping(target = "className", source = "studentSchedule.classSchedule.classEntity.className")
    @Mapping(target = "parent", source = "studentSchedule.student.parent")
    StudentScheduleDTO toStudentScheduleDTO(StudentSchedule studentSchedule);

    List<StudentScheduleDTO> toStudentScheduleDTOList(List<StudentSchedule> studentSchedules);
}
