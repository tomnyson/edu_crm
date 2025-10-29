package brk.mgmt.service.services.identity;

import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;

import java.util.List;
import java.util.Optional;

public interface UserStrategy {
    String BEAN_NAME = "UserStrategy_";

    <T extends BaseUserDTO> Optional<T> findFor(Object principal, List<UserRoleEnum> roles);
}
