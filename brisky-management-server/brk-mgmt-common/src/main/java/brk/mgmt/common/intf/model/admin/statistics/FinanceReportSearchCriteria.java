package brk.mgmt.common.intf.model.admin.statistics;

import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FinanceReportSearchCriteria extends BaseSearchCriteria {
    Date from;
    Date to;
}
