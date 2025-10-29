package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomTypeEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.util.Date;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassScheduleDTO {
    UUID uuid;
    UUID classUuid;
    UUID classroomUuid;
    String classroomName;
    String className;
    ClassroomTypeEnum classroomType;
    String timeSlot;
    DayOfWeek dayOfWeek;
    Date startDate;
    Date endDate;
    UUID teacherUuid;
    String teacherName;
    String teacherTimeSlot;
    String teacherColor;
    Date teacherStartDate;
    String description;
    ClassStatusEnum status;
    UUID foreignTeacherUuid;
    String foreignTeacherName;
    Date foreignTeacherStartDate;
    String foreignTeacherTimeSlot;
    UUID teachingAssistantUuid;
    String teachingAssistantName;
    Date teachingAssistantStartDate;
    String teachingAssistantTimeSlot;
    UUID reviewerUuid;
    String reviewerName;
    Date reviewerStartDate;
    Date lastUpdatedDate;
}