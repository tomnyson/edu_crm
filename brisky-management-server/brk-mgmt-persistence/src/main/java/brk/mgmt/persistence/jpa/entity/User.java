package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.UserStatusEnum;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_user")
public class User extends BaseUser {

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    UserStatusEnum status;
}
