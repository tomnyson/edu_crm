package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.ReferralSourceTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.persistence.jpa.entity.Student;
import brk.mgmt.persistence.jpa.entity.Student_;
import brk.mgmt.persistence.jpa.entity.User;
import brk.mgmt.persistence.jpa.entity.User_;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface StudentRepository extends BaseUserRepository<Student, UUID>, JpaSpecificationExecutor<Student> {
    static Specification<Student> withName(@Nullable String value) {
        if (value == null) {
            return null;
        }
        final String nameValue = JPACriteriaUtil.toLikeValue(value).toLowerCase();
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get(Student_.firstName)), nameValue),
                cb.like(cb.lower(root.get(Student_.lastName)), nameValue),
                cb.like(cb.lower(root.get(Student_.displayName)), nameValue)
        );
    }

    static Specification<Student> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        final String branchUuidLikeValue = JPACriteriaUtil.toLikeValue(branchUuid.toString()).toLowerCase();
        return (root, cq, cb) -> cb.like(root.get(Student_.branchUuids), branchUuidLikeValue);
    }

    static Specification<Student> withStudentExcludedStatuses(@Nullable List<StudentStatusEnum> excludedStatuses) {
        if (excludedStatuses == null) {
            return null;
        }
        return (root, cq, cb) -> cb.not(root.get(Student_.status).in(excludedStatuses));
    }

    static Specification<Student> withStudentStatus(@Nullable StudentStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Student_.status), status);
    }

    static Specification<Student> withBirthdayInMonth(@Nullable Integer month) {
        if (month == null) {
            return null;
        }
        String monthLikeValue = (month < 10 ? "%-0" : "%-") + month + "-%";
        return (root, cq, cb) -> cb.like(
                cb.function("TO_CHAR", String.class, root.get(Student_.birthday), cb.literal("YYYY-MM-DD")),
                monthLikeValue
        );
    }

    static Specification<Student> withReferralSource(@Nullable ReferralSourceTypeEnum source) {
        if (source == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Student_.referralSource), source);
    }

    static Specification<Student> withParentName(@Nullable String parentName) {
        if (parentName == null) {
            return null;
        }
        final String parentNameLikeValue = JPACriteriaUtil.toLikeValue(parentName).toLowerCase();
        return (root, cq, cb) -> {
            Path<User> rParent = root.get(Student_.parent);
            return cb.like(cb.lower(rParent.get(User_.firstName)), parentNameLikeValue);
        };
    }

    static Specification<Student> withParentPhone(@Nullable String parentPhone) {
        if (parentPhone == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<User> rParent = root.get(Student_.parent);
            return cb.equal(rParent.get(User_.mobile), parentPhone);
        };
    }

    List<Student> findAllByBranchUuidsContainingAndStatusInAndStatusUpdatedAtBetween(String branchUuid, Set<StudentStatusEnum> statuses,
                                                                                     LocalDateTime updatedFrom,
                                                                                     LocalDateTime updatedTo);

    List<Student> findAllByBranchUuidsContainingAndUsernameIn(String branchUuid, Set<String> usernameSet);

    Student findFirstByBranchUuidsContainingAndUsername(String branchUuid, String username);

    List<Student> findAllByBranchUuidsContainingAndStatusIn(String branchUuid, List<StudentStatusEnum> statuses);

    Student findFirstByUuidAndStatusIn(UUID studentUuid, List<StudentStatusEnum> statuses);

    @Query("select s.uuid from Student s where s.status in :statuses")
    List<UUID> findAllStudentUuidsWithStatus(@Param("statuses") List<StudentStatusEnum> statuses);
}
