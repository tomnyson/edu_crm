package brk.mgmt.common.intf.enums.invoices;

public enum PaymentContractTypeEnum {
    NEW,
    RENEW,
    VIRTUAL_CONTRACT, // VIRTUAL_CONTRACT is used for financial purpose only, no affect to linked class
    ITEM // Invoice with item package only
}
