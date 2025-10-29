package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentHistoryInformation {
    UUID classUuid;
    Integer completedQuantity;
    Integer absenceQuantity;
    Integer madeUpQuantity;
    Integer makeUpUncompletedQuantity;
    List<StudentHistoryDetailsInformation> details;
}
