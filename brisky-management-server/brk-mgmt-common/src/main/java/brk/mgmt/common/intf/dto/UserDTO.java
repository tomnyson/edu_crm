package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.GenderEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDTO extends BaseUserDTO {
    UserStatusEnum status;
}
