package brk.mgmt.common.intf.model.admin.statistics;

import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentStatRequest extends BaseStatRequest {
    Set<StudentStatusEnum> studentStatuses;

    boolean countTotal = true;
}
