package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.dto.StudentDTO;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentDisabledInformation {
    UUID studentUuid;
    StudentDTO studentValue;
    Date disabledDate;
    String note;
    String subNote;
}