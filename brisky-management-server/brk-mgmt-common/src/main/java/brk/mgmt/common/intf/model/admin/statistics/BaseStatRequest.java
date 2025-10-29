package brk.mgmt.common.intf.model.admin.statistics;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseStatRequest {
    @NonNull
    Date from;

    @NonNull
    Date to;
}
