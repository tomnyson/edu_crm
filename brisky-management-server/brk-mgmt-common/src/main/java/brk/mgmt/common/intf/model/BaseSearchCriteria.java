package brk.mgmt.common.intf.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseSearchCriteria {
    int pageSize = 30;
    int pageNumber = 0;
    UUID branchUuid;
    String orderBy;
    String order;
    String any;
    boolean showCreatedUser = false;
}
