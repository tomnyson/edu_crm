package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class ClassTeacherHistory {
    UUID teacherUuid;
    String teacherName;
    String additionalInfo;
    String description;
    Date teacherActiveDate;
}
