package brk.mgmt.common.intf.enums;

import java.util.Arrays;

public enum UserStatusEnum {
    ACTIVE("Kích hoạt"),
    LOCKED("Tạm dừng"),
    INACTIVE("Tạm khoá"),
    UNLOCKED;

    private final String[] values;

    UserStatusEnum(String... values) {
        this.values = values;
    }

    public String[] getValues() {
        if (values == null) {
            return new String[]{};
        }
        return values;
    }

    public static UserStatusEnum of(String rawValue) {
        if (rawValue == null || rawValue.isEmpty()) {
            return UserStatusEnum.INACTIVE;
        }
        for (UserStatusEnum status : UserStatusEnum.values()) {
            if (Arrays.asList(status.getValues()).contains(rawValue)) {
                return status;
            }
        }
        return UserStatusEnum.INACTIVE;
    }
}
