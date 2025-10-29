package brk.mgmt.service.services.identity;

import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.security.authentication.AuthUser;
import omnibox.springframework.security.authentication.AuthenticationAdapter;
import omnibox.springframework.security.authentication.DefaultUserDetailsService;
import omnibox.springframework.security.authentication.UserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDetailsService extends DefaultUserDetailsService {

    @Value("${security.max-retries}")
    Integer maxRetries = 5;

    public UserDetailsService(AuthenticationAdapter authenticationAdapter) {
        super(authenticationAdapter);
    }

    private boolean hasDisabled(Integer numberOfRetries) {
        return Optional.ofNullable(numberOfRetries).map(times -> times >= maxRetries).orElse(false);
    }

    @Override
    protected UserDetails buildUserInfo(Object userInfo) {
        if (userInfo instanceof BaseUserDTO userDTO) {
            return AuthUser.withUsername(userDTO.getUsername())
                    .uuid(userDTO.getUuid())
                    .branchUuids(userDTO.getBranchUuids())
                    .roles(userDTO.getRoles().stream().map(UserRoleEnum::name).toList())
                    .email(userDTO.getEmail() != null ? userDTO.getEmail() : "")
                    .countryCode(userDTO.getCountryCode())
                    .mobile(userDTO.getMobile())
                    .password(userDTO.getPassword())
                    .accountExpired(false)
                    .accountLocked(this.isAccountLocked(userDTO))
                    .credentialsExpired(false)
                    .disabled(hasDisabled(userDTO.getRetryTimes()))
                    .build();
        }
        return null;
    }

    private boolean isAccountLocked(Object user) {
        try {
            if (user instanceof UserDTO) {
                return ((UserDTO) user).getStatus() == UserStatusEnum.LOCKED;
            } else if (user instanceof TeacherDTO) {
                return ((TeacherDTO) user).getStatus() == UserStatusEnum.LOCKED;
            }
            return ((StudentDTO) user).getStatus() == StudentStatusEnum.STD_INACTIVE;
        } catch (Exception ignore) {
            return true;
        }
    }
}
