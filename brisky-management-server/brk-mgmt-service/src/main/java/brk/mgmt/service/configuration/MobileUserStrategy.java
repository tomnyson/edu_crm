package brk.mgmt.service.configuration;

import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.service.services.identity.UserStrategy;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.security.authentication.AuthenticationAdapter;
import omnibox.springframework.security.authentication.MobilePrincipal;
import omnibox.springframework.security.jwt.strategy.AuthStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component(UserStrategy.BEAN_NAME + AuthStrategy.MOBILE)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MobileUserStrategy implements UserStrategy {
    AuthenticationAdapter authenticationAdapter;

    @Override
    public <T extends BaseUserDTO> Optional<T> findFor(Object principal, List<UserRoleEnum> roles) {
        MobilePrincipal mobilePrincipal = (MobilePrincipal) principal;
        return (Optional<T>) authenticationAdapter.findByUserMobile(mobilePrincipal.getCountryCode(),
                mobilePrincipal.getMobile(), roles);
    }
}
