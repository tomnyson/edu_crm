package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.ReferralSourceTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentDTO extends BaseUserDTO {
    UUID parentUuid;
    UUID parent2Uuid;
    LocalDateTime statusUpdatedAt;
    Integer completedClasses;
    Integer registeredClasses;
    UserDTO parent;
    UserDTO parent2;
    ReferralSourceTypeEnum referralSource;
    String entranceTestResult;
    String note;
    String subNote;
    List<StudentScheduleDTO> schedule;
    StudentStatusEnum status;
}
