package brk.mgmt.common.intf.model.admin.statistics;

import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentStatResponse extends BaseStatResponse {
    List<StudentStat> studentStats = new ArrayList<>();

    @AllArgsConstructor
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class StudentStat {
        StudentStatusEnum status;
        @Min(0)
        long count;
    }
}
