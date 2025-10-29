package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StoreTransferRequest {
    UUID fromBranchUuid;
    UUID toBranchUuid;
    Integer quantity;
}
