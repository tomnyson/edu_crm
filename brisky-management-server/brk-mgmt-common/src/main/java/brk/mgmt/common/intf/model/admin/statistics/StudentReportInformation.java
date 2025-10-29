package brk.mgmt.common.intf.model.admin.statistics;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentReportInformation {
    UUID studentUuid;
    String studentName;
    int totalSessions;
    int completedQuantity;
    int absenceQuantity;
    int madeUpQuantity;
    int madeUpUncompletedQuantity;
    int loaQuantity;
}
