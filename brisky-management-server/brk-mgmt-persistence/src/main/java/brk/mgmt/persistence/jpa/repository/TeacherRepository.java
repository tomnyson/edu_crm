package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.enums.UserStatusEnum;
import brk.mgmt.persistence.jpa.entity.Teacher;
import brk.mgmt.persistence.jpa.entity.Teacher_;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TeacherRepository extends BaseUserRepository<Teacher, UUID>, JpaSpecificationExecutor<Teacher> {
    static Specification<Teacher> withAny(@Nullable String value) {
        if (value == null) {
            return null;
        }
        final String anyValue = JPACriteriaUtil.toLikeValue(value).toLowerCase();
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get(Teacher_.displayName)), anyValue),
                cb.like(cb.lower(root.get(Teacher_.firstName)), anyValue),
                cb.like(cb.lower(root.get(Teacher_.lastName)), anyValue)
        );
    }

    static Specification<Teacher> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        final String branchUuidLikeValue = JPACriteriaUtil.toLikeValue(branchUuid.toString()).toLowerCase();
        return (root, cq, cb) -> cb.like(root.get(Teacher_.branchUuids), branchUuidLikeValue);
    }

    static Specification<Teacher> withStatus(@Nullable UserStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Teacher_.status), status);
    }

    static Specification<Teacher> withRole(@Nullable UserRoleEnum role) {
        if (role == null) {
            return null;
        }
        final String roleLikeValue = JPACriteriaUtil.toLikeValue(role.name());
        return (root, cq, cb) -> cb.like(root.get(Teacher_.roles), roleLikeValue);
    }

    List<Teacher> findAllByBranchUuidsContainingAndUsernameIn(String branchUuid, Set<String> usernameSet);

    Teacher findFirstByBranchUuidsLikeAndUsername(String branchUuidLike, String username);

    List<Teacher> findAllByBranchUuidsContaining(String branchUuid);

    List<Teacher> findAllByUuidIn(List<UUID> teacherUuids);
}
