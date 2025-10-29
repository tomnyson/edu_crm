package omnibox.springframework.security.authentication;

import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.SimpleAuthorityMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;

@Log4j2
public class AuthUser implements UserDetails, CredentialsContainer {
    private final UUID uuid;

    private final List<UUID> branchUuids;

    private final String countryCode;

    private final String mobile;

    private final String email;

    private String password;

    private final String username;

    private final Collection<? extends GrantedAuthority> authorities;

    private final boolean accountNonExpired;

    private final boolean accountNonLocked;

    private final boolean credentialsNonExpired;

    private final boolean enabled;

    /**
     * Calls the more complex constructor with all boolean arguments set to {@code true}.
     */
    public AuthUser(UUID uuid, List<UUID> branchUuids, String emailOrUsername, String password, Collection<? extends GrantedAuthority> authorities) {
        this(uuid, branchUuids, emailOrUsername, null, null, emailOrUsername, password, true, true, true, true, authorities);
    }

    /**
     * Calls the more complex constructor with all boolean arguments set to {@code true}.
     */
    public AuthUser(UUID uuid, List<UUID> branchUuids, String countryCode, String mobile, String password, Collection<? extends GrantedAuthority> authorities) {
        this(uuid, branchUuids, null, countryCode, mobile, null, password, true, true, true, true, authorities);
    }


    /**
     * Construct the <code>User</code> with the details required by
     * {@link org.springframework.security.authentication.dao.DaoAuthenticationProvider}.
     *
     * @param username              the username presented to the
     *                              <code>DaoAuthenticationProvider</code>
     * @param password              the password that should be presented to the
     *                              <code>DaoAuthenticationProvider</code>
     * @param enabled               set to <code>true</code> if the user is enabled
     * @param accountNonExpired     set to <code>true</code> if the account has not expired
     * @param credentialsNonExpired set to <code>true</code> if the credentials have not
     *                              expired
     * @param accountNonLocked      set to <code>true</code> if the account is not locked
     * @param authorities           the authorities that should be granted to the caller if they
     *                              presented the correct username and password and the user is enabled. Not null.
     * @throws IllegalArgumentException if a <code>null</code> value was passed either as
     *                                  a parameter or as an element in the <code>GrantedAuthority</code> collection
     */
    public AuthUser(UUID uuid, List<UUID> branchUuids, String email, String countryCode, String mobile, String username, String password, boolean enabled,
                    boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked,
                    Collection<? extends GrantedAuthority> authorities) {
        Assert.isTrue(username != null && !username.isEmpty() && password != null,
                "Cannot pass null or empty values to constructor");
        this.uuid = uuid;
        this.branchUuids = branchUuids;
        this.email = this.manipulateEmail(email);
        this.countryCode = countryCode;
        this.mobile = mobile;
        this.username = username;
        this.password = password;
        this.enabled = enabled;
        this.accountNonExpired = accountNonExpired;
        this.credentialsNonExpired = credentialsNonExpired;
        this.accountNonLocked = accountNonLocked;
        this.authorities = authorities;
    }

    private String manipulateEmail(String email) {
        if (Pattern.compile(DefaultConstant.EMAIL_PATTERN).matcher(email).matches()) {
            return email;
        }
        return null;
    }

    @Override
    public String getEmail() {
        return this.email;
    }

    @Override
    public String getCountryCode() {
        return this.countryCode;
    }

    @Override
    public String getMobile() {
        return this.mobile;
    }

    @Override
    public UUID getUuid() {
        return this.uuid;
    }

    @Override
    public List<UUID> getBranchUuids() {
        return this.branchUuids;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getBcryptPassword() {
        return new BCryptPasswordEncoder(DefaultConstant.BCRYPT_STRENGTH).encode(this.password);
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.credentialsNonExpired;
    }

    @Override
    public void eraseCredentials() {
        this.password = null;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof AuthUser user) {
            if (Objects.nonNull(this.email) && Objects.nonNull(user.email))
                return this.email.equals(user.email);
            else if (Objects.nonNull(this.countryCode) && Objects.nonNull(user.countryCode)
                    && Objects.nonNull(this.mobile) && Objects.nonNull(user.mobile))
                return this.countryCode.equals(user.countryCode)
                        && this.mobile.equals(user.mobile);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.username.hashCode();
    }

    @Override
    public String toString() {
        String sb = getClass().getName() + " [" +
                "Email=" + this.email + ", " +
                "CountryCode=" + this.countryCode + ", " +
                "Mobile=" + this.mobile + ", " +
                "Username=" + this.username + ", " +
                "Password=[PROTECTED], " +
                "Enabled=" + this.enabled + ", " +
                "AccountNonExpired=" + this.accountNonExpired + ", " +
                "credentialsNonExpired=" + this.credentialsNonExpired + ", " +
                "AccountNonLocked=" + this.accountNonLocked + ", " +
                "Granted Authorities=" + this.authorities + "]";
        log.debug("AuthUser details: {}", sb);
        return sb;
    }

    public static AuthUserBuilder withUsername(String username) {
        return builder().username(username);
    }

    public static AuthUserBuilder builder() {
        return new AuthUserBuilder();
    }

    /**
     * Customer builder class with additional operations
     */
    public static final class AuthUserBuilder {

        private UUID uuid;

        private List<UUID> branchUuids;

        private String countryCode;

        private String mobile;

        private String email;

        private String username;

        private String password;

        private Collection<? extends GrantedAuthority> authorities;

        private boolean accountExpired;

        private boolean accountLocked;

        private boolean credentialsExpired;

        private boolean disabled;

        private Function<String, String> passwordEncoder = (password) -> password;

        private AuthUserBuilder() {
        }

        public AuthUserBuilder uuid(UUID uuid) {
            Assert.notNull(uuid, "uuid cannot be null");
            this.uuid = uuid;
            return this;
        }

        public AuthUserBuilder branchUuids(List<UUID> branchUuids) {
            Assert.notNull(branchUuids, "branchUuids cannot be null");
            this.branchUuids = branchUuids;
            return this;
        }

        public AuthUserBuilder email(String email) {
            Assert.notNull(email, "email cannot be null");
            this.email = email;
            return this;
        }

        public AuthUserBuilder countryCode(String countryCode) {
            log.debug("CountryCode cannot be null! userId {}", this.uuid);
            this.countryCode = countryCode;
            return this;
        }

        public AuthUserBuilder mobile(String mobile) {
            Assert.notNull(mobile, "mobile cannot be null");
            this.mobile = mobile;
            return this;
        }

        public AuthUserBuilder username(String username) {
            Assert.notNull(username, "username cannot be null");
            this.username = username;
            return this;
        }

        public AuthUserBuilder password(String password) {
            Assert.notNull(password, "password cannot be null");
            this.password = password;
            return this;
        }

        public AuthUserBuilder passwordEncoder(Function<String, String> encoder) {
            Assert.notNull(encoder, "encoder cannot be null");
            this.passwordEncoder = encoder;
            return this;
        }

        public AuthUserBuilder roles(List<String> roles) {
            return this.authorities(new SimpleAuthorityMapper().mapAuthorities(roles.stream().map(SimpleGrantedAuthority::new).toList()));
        }

        public AuthUserBuilder authorities(Collection<? extends GrantedAuthority> authorities) {
            this.authorities = authorities;
            return this;
        }

        public AuthUserBuilder accountExpired(boolean accountExpired) {
            this.accountExpired = accountExpired;
            return this;
        }

        public AuthUserBuilder accountLocked(boolean accountLocked) {
            this.accountLocked = accountLocked;
            return this;
        }

        public AuthUserBuilder credentialsExpired(boolean credentialsExpired) {
            this.credentialsExpired = credentialsExpired;
            return this;
        }

        public AuthUserBuilder disabled(boolean disabled) {
            this.disabled = disabled;
            return this;
        }

        public UserDetails build() {
            String encodedPassword = this.passwordEncoder.apply(this.password);
            return new AuthUser(this.uuid, this.branchUuids, this.email, this.countryCode, this.mobile, this.username, encodedPassword,
                    !this.disabled, !this.accountExpired, !this.credentialsExpired, !this.accountLocked, this.authorities);
        }
    }
}
