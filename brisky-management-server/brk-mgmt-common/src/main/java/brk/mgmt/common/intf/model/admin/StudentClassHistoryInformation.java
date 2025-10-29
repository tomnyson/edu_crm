package brk.mgmt.common.intf.model.admin;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentClassHistoryInformation {
    Map<String, StudentHistoryInformation> classHistoryDetails;
}
