package brk.mgmt.common.intf.model.admin;

import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.enums.DepartmentEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.List;

@SuperBuilder
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StaffInformation extends BaseUserDTO {
    UserStatusEnum status;
    String teacherScheduleColor;
    List<DepartmentEnum> departments;
}
