package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.persistence.jpa.entity.User;
import brk.mgmt.persistence.jpa.entity.User_;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface UserRepository extends BaseUserRepository<User, UUID>, JpaSpecificationExecutor<User> {
    static Specification<User> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        String strBranchUuid = JPACriteriaUtil.toLikeValue(branchUuid.toString());
        return (root, cq, cb) -> cb.like(root.get(User_.branchUuids), strBranchUuid);
    }

    static Specification<User> withRolesIn(@Nullable List<UserRoleEnum> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            roles.forEach(role -> predicates.add(cb.like(root.get(User_.roles),
                    JPACriteriaUtil.toLikeValue(role.name()))));
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }

    static Specification<User> withName(@Nullable String value) {
        if (value == null) {
            return null;
        }
        final String nameValue = JPACriteriaUtil.toLikeValue(value).toLowerCase();
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get(User_.firstName)), nameValue),
                cb.like(cb.lower(root.get(User_.lastName)), nameValue),
                cb.like(cb.lower(root.get(User_.displayName)), nameValue)
        );
    }

    static Specification<User> withExcludedStatuses(@Nullable List<UserStatusEnum> excludedStatuses) {
        if (excludedStatuses == null) {
            return null;
        }
        return (root, cq, cb) -> cb.not(root.get(User_.status).in(excludedStatuses));
    }

    static Specification<User> withStatus(@Nullable UserStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(User_.status), status);
    }

    static Specification<User> withParentPhone(@Nullable String parentPhone) {
        if (parentPhone == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(User_.mobile), parentPhone);
    }

    List<User> findAllByBranchUuidsContainingAndMobileIn(String branchUuid, Set<String> mobileSet);

    List<User> findAllByBranchUuidsContainingAndRolesContaining(String branchUuid, String role);

    List<User> findAllByRoles(String role);
}
