package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.HolidayStatusEnum;
import brk.mgmt.persistence.jpa.entity.Holiday;
import brk.mgmt.persistence.jpa.entity.Holiday_;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.lang.Nullable;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface HolidayRepository extends CrudRepository<Holiday, UUID>, JpaSpecificationExecutor<Holiday> {
    static Specification<Holiday> withAny(@Nullable String value) {
        if (value == null) {
            return null;
        }
        final String anyValue = JPACriteriaUtil.toLikeValue(value).toLowerCase();
        return (root, cq, cb) -> cb.like(cb.lower(root.get(Holiday_.name)), anyValue);
    }

    static Specification<Holiday> withStatus(@Nullable HolidayStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Holiday_.status), status);
    }

    static Specification<Holiday> withinDateRange(@Nullable Date from, @Nullable Date to) {
        if (from == null && to == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Predicate fromPredicate = null;
            if (from != null) {
                fromPredicate = cb.or(
                        cb.greaterThanOrEqualTo(root.get(Holiday_.endDate), from),
                        cb.isNull(root.get(Holiday_.endDate))
                );
            }
            Predicate toPredicate = null;
            if (to != null) {
                toPredicate = cb.or(
                        cb.lessThanOrEqualTo(root.get(Holiday_.startDate), to),
                        cb.isNull(root.get(Holiday_.startDate))
                );
            }
            return cb.and(fromPredicate, toPredicate);
        };
    }

    List<Holiday> findAllByEndDateBetweenAndStatus(Date from, Date to, HolidayStatusEnum status);

    List<Holiday> findAllByStartDateGreaterThanEqualAndStatus(Date startDate, HolidayStatusEnum status);

    List<Holiday> findAllByEndDateGreaterThanEqualAndStatusAndExcludedClassUuidsNotContains(Date startDate,
                                                                                            HolidayStatusEnum status,
                                                                                            String excludedClassUuid);

    List<Holiday> findAllByEndDateBetweenAndStatusAndExcludedClassUuidsNotContains(Date startDate,
                                                                                   Date endDate,
                                                                                   HolidayStatusEnum status,
                                                                                   String excludedClassUuid);

    List<Holiday> findAllByStatus(HolidayStatusEnum status);
}
