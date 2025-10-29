package brk.mgmt.common.intf.model.auth;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginMobileRequest {
    @NonNull
    String countryCode;

    @NonNull
    String mobile;

    @NonNull
    String password;
}
