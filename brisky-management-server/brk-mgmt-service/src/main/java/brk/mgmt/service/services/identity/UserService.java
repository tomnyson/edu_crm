package brk.mgmt.service.services.identity;

import brk.mgmt.common.intf.adapter.AdminAdapter;
import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    Map<String, UserStrategy> userStrategyMap;
    AdminAdapter adminAdapter;

    public <T extends BaseUserDTO> T getProfileFor(Authentication authentication) {
        String authStrategy = authentication.getName();
        Object principal = authentication.getPrincipal();
        List<UserRoleEnum> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(UserRoleEnum::of)
                .toList();
        UserStrategy userStrategy = userStrategyMap.get(UserStrategy.BEAN_NAME + authStrategy);
        Optional<T> optionalUser = userStrategy.findFor(principal, roles);
        return optionalUser.map(user -> {
            user.setPassword(null);
            user.setRetryTimes(null);
            return user;
        }).orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Technical error occurred, cannot find user"));
    }

    public List<UserDTO> getAllParents(UUID branchUuid) {
        return adminAdapter.getAllParents(branchUuid);
    }
}
