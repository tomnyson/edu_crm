package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.model.BaseSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@FieldDefaults(level = AccessLevel.PUBLIC)
public class JPACriteriaUtil {

    public static String toLikeValue(String value) {
        String likeValue = value.replaceAll("\\*", "%");
        if (!likeValue.startsWith("%")) {
            likeValue = "%".concat(likeValue);
        }
        if (!likeValue.endsWith("%")) {
            likeValue = likeValue.concat("%");
        }
        return likeValue;
    }

    public static Pageable buildPageRequest(BaseSearchCriteria criteria) {
        if (StringUtils.isNotBlank(criteria.getOrderBy()) && criteria.getOrder() != null) {
            Sort.Direction direction = criteria.getOrder().equalsIgnoreCase("asc") ? Sort.Direction.ASC :
                    Sort.Direction.DESC;
            return PageRequest.of(criteria.getPageNumber(), criteria.getPageSize(), Sort.by(direction,
                    criteria.getOrderBy()));
        }
        return PageRequest.of(criteria.getPageNumber(), criteria.getPageSize());
    }
}
