package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentDebtDTO {
    UUID uuid;
    UUID branchUuid;
    UUID studentUuid;
    UUID classUuid;
    UUID studentScheduleUuid;
    UUID invoiceUuid;
    List<Date> debtDates;
    StudentDebtTypeEnum debtType;
    StudentDebtStatusEnum status;
    String note;
    Integer debtQuantity;
}
