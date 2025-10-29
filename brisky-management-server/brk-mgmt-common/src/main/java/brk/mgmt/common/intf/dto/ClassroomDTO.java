package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomTypeEnum;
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
public class ClassroomDTO {
    UUID uuid;
    UUID branchUuid;
    String classroomId;
    String classroomName;
    String description;
    ClassroomTypeEnum classroomType;
    ClassroomStatusEnum status;
}
