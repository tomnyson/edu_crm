package brk.mgmt.common.intf.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StoreHistoryDTO {
    UUID uuid;
    UUID storeUuid;
    UUID branchUuid;
    Date addedDate;
    UUID receivedUserUuid;
    Integer addQuantity;
    String packageName;
}
