package brk.mgmt.common.intf.enums.invoices;

import java.util.Arrays;

public enum PackageStatusEnum {
    ACTIVE("Hoạt động"),
    INACTIVE("Tạm khoá");

    private final String[] values;

    PackageStatusEnum(String... values) {
        this.values = values;
    }

    public String[] getValues() {
        if (values == null) {
            return new String[]{};
        }
        return values;
    }

    public static PackageStatusEnum of(String status) {
        if (status == null || status.isEmpty()) {
            return PackageStatusEnum.ACTIVE;
        }
        for (PackageStatusEnum statusEnum : PackageStatusEnum.values()) {
            if (Arrays.asList(statusEnum.getValues()).contains(status)) {
                return statusEnum;
            }
        }
        return PackageStatusEnum.INACTIVE;
    }
}
