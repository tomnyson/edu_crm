package brk.mgmt.common.intf.model.student;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentTransferRequest {
    Date currentScheduleEndDate;
    UUID newClassUuid;
    Date newScheduleStartDate;
    int numberOfSessions;
    String note;
}