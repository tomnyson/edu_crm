package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.GenderEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@MappedSuperclass
public abstract class BaseUser extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "username", nullable = false)
    String username;

    @Column(name = "display_name")
    String displayName;

    @Column(name = "branch_uuids")
    String branchUuids;

    @Column(name = "password")
    String password;

    @Column(name = "first_name")
    String firstName;

    @Column(name = "last_name")
    String lastName;

    @Column(name = "dob")
    @Convert(converter = JPADateConverter.class)
    Date birthday;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    GenderEnum gender;

    @Column(name = "country_code")
    String countryCode;

    @Column(name = "country")
    String country;

    @Column(name = "mobile", nullable = false)
    String mobile;

    String email;

    @Column(name = "address_1")
    String address1;

    @Column(name = "address_2")
    String address2;

    @Column(name = "address_3")
    String address3;

    @Column(name = "last_login")
    LocalDateTime lastLogin;

    @Column(name = "retry_times")
    Integer retryTimes;

    String roles;

    @Column(name = "start_date")
    @Convert(converter = JPADateConverter.class)
    Date startDate;

    @Column(name = "contract_link")
    String contractLink;

//    TODO change data type later => need compatibility between env (PostGreSQL) vs local (H2)
//    @Type(ListArrayType.class)
//    @Column(
//            name = "user_roles",
//            columnDefinition = "text[]"
//    )
//    List<String> userRoles;


    public String getNiceName() {
        String fullName = StringUtils.defaultIfBlank(this.firstName, "")
                .concat(" ")
                .concat(StringUtils.defaultIfBlank(this.lastName, ""))
                .trim();
        String displayName = Optional.ofNullable(this.displayName).orElse("");
        if (StringUtils.isNotBlank(fullName) && StringUtils.isNotBlank(displayName)) {
            return fullName.concat(" - ").concat(displayName);
        }
        return StringUtils.defaultIfBlank(fullName, this.displayName);
    }
}
