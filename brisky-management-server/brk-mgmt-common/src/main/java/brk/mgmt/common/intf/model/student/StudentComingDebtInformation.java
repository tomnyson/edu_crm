package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentComingDebtInformation extends StudentDebtInformation {
    StudentScheduleStatusEnum status;
    Date startDate;
    Date endDate;
}