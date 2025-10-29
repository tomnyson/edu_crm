package brk.mgmt.common.intf.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseSearchResponse<T> {
    long total;
    long currentPage;
    List<T> results;
}
