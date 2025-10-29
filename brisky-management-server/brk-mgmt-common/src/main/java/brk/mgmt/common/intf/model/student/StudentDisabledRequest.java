package brk.mgmt.common.intf.model.student;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentDisabledRequest {
    String note;
    Date disabledDate;
}
