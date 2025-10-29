package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassTimelineInformation {
    UUID uuid;
    int addedSessions;
    Date creationDate;
    Date startDate;
    Date endDate;
}
