package brk.mgmt.common.intf.enums;

import java.util.Arrays;

public enum GenderEnum {
    MALE("Nam"),
    FEMALE("Nữ"),
    UNKNOWN;

    private final String[] values;

    GenderEnum(String... values) {
        this.values = values;
    }

    public String[] getValues() {
        if (values == null) {
            return new String[]{};
        }
        return values;
    }

    public static GenderEnum of(String gender) {
        for (GenderEnum genderEnum : GenderEnum.values()) {
            if (Arrays.asList(genderEnum.getValues()).contains(gender)) {
                return genderEnum;
            }
        }
        return GenderEnum.UNKNOWN;
    }
}
