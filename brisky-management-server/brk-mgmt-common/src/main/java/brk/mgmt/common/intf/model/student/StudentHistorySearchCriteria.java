package brk.mgmt.common.intf.model.student;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentHistorySearchCriteria {
    UUID classUuid;
    Date from;
    Date to;
}
