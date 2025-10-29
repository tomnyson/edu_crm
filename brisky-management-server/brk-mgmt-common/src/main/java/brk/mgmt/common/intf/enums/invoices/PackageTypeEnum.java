package brk.mgmt.common.intf.enums.invoices;

import java.util.List;

public enum PackageTypeEnum {
    COURSE,
    ITEM,
    DISCOUNT_AMOUNT,
    DISCOUNT_PERCENTAGE;

    public static final List<PackageTypeEnum> discounts = List.of(DISCOUNT_AMOUNT, DISCOUNT_PERCENTAGE);
}
