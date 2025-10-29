package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.CourseStatusEnum;
import brk.mgmt.common.intf.enums.classes.CourseTypeEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CourseDTO {
    UUID uuid;
    UUID branchUuid;
    String courseName;
    CourseTypeEnum courseType;
    CourseStatusEnum status;
}
