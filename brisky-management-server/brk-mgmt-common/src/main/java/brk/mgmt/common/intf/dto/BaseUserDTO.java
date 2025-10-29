package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.GenderEnum;
import brk.mgmt.common.intf.enums.UserRoleEnum;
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
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseUserDTO {
    UUID uuid;
    List<UUID> branchUuids;
    String username;
    String displayName;
    String password;
    String firstName;
    String lastName;
    String niceName;
    Date birthday;
    GenderEnum gender;
    String countryCode;
    String country;
    String mobile;
    String email;
    String address1;
    String address2;
    String address3;
    Integer retryTimes;
    List<UserRoleEnum> roles;
    Date startDate;
    String contractLink;
}
