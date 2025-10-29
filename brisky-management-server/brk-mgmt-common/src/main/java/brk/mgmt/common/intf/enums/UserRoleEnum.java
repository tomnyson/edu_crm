package brk.mgmt.common.intf.enums;

import lombok.Getter;
import omnibox.springframework.restinterface.constants.DefaultConstant;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Getter
public enum UserRoleEnum {
    // sys_admin
    ADMINISTRATOR(DepartmentEnum.ALL),

    // officers
    OW_CUSTOMER_SERVICE(DepartmentEnum.OFFICE),
    OW_FINANCE(DepartmentEnum.OFFICE),

    // teachers
    T_NATIVE(DepartmentEnum.ACADEMIC),
    T_ASSISTANT(DepartmentEnum.ACADEMIC),
    T_FOREIGNER(DepartmentEnum.ACADEMIC),

    // users
    U_STUDENT(DepartmentEnum.NONE),
    U_PARENT(DepartmentEnum.NONE);

    private final DepartmentEnum department;

    public static final List<UserRoleEnum> staffs = List.of(ADMINISTRATOR,
            OW_CUSTOMER_SERVICE, OW_FINANCE,
            T_NATIVE, T_ASSISTANT, T_FOREIGNER);

    UserRoleEnum(DepartmentEnum department) {
        this.department = department;
    }

    public static UserRoleEnum of(String rawValue) {
        // trim default role prefix from Spring Security
        if (rawValue.startsWith(DefaultConstant.DEFAULT_ROLE_PREFIX)) {
            rawValue = rawValue.substring(DefaultConstant.DEFAULT_ROLE_PREFIX.length());
        }

        try {
            return UserRoleEnum.valueOf(rawValue);
        } catch (IllegalArgumentException ignore) {
            return null;
        }
    }

    public List<UserRoleEnum> fromDepartment(DepartmentEnum dept) {
        return Arrays.stream(UserRoleEnum.values()).filter(r -> r.getDepartment() == dept).toList();
    }

    public boolean isTeacher() {
        return this.department == DepartmentEnum.ACADEMIC;
    }

    public boolean isOfficer() {
        return this.department == DepartmentEnum.OFFICE;
    }

    public boolean isNormalUser() {
        return this.department == DepartmentEnum.NONE;
    }

    public boolean isAdmin() {
        return this.department == DepartmentEnum.ALL;
    }
}
