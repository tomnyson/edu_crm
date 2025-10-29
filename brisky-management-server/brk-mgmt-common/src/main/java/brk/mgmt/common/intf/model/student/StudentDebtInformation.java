package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@SuperBuilder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentDebtInformation {
    PackageDTO packageValue;
    ClassDTO classValue;
    StudentDTO studentValue;
    StudentStatusEnum debtStatus;
    LocalDateTime lastCourseEndDate;
    LocalDateTime debtStartingDate;
    Integer debtQuantity;
    String debtNote;
    UUID debtNoteUuid;
}