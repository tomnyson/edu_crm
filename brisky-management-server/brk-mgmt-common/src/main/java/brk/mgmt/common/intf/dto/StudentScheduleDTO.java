package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassroomTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentScheduleDTO {
    UUID uuid;
    UUID classScheduleUuid;
    String className;
    UUID classroomUuid;
    String classroomName;
    ClassroomTypeEnum classroomType;
    UUID studentUuid;
    String studentName;
    Date birthday;
    UUID teacherUuid;
    String teacherName;
    String timeSlot;
    Integer registeredQuantity;
    Integer loaQuantity;
    Date startDate;
    Date endDate;
    Integer completedQuantity;
    Integer transferQuantity;
    Integer weekDay;
    String description;
    StudentScheduleStatusEnum status;
    UserDTO parent;
}