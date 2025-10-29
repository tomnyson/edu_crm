package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.UserStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TeacherDTO extends BaseUserDTO {
    UserStatusEnum status;
    String nativeLanguage;
    String fluentLanguages;
    String teacherScheduleColor;
}
