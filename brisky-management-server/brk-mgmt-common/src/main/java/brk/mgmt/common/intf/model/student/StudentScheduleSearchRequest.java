package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentScheduleSearchRequest {
    List<UUID> classScheduleUuids;
    StudentScheduleStatusEnum studentStatus;
}