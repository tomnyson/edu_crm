package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassSchedule_;
import brk.mgmt.persistence.jpa.entity.Class_;
import jakarta.persistence.criteria.ListJoin;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.lang.Nullable;

import java.util.UUID;

public interface ClassRepository extends CrudRepository<Class, UUID>, JpaSpecificationExecutor<Class> {
    static Specification<Class> withAny(@Nullable String value) {
        if (value == null) {
            return null;
        }
        final String anyValue = JPACriteriaUtil.toLikeValue(value).toLowerCase();
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get(Class_.className)), anyValue),
                cb.like(cb.lower(root.get(Class_.classId)), anyValue)
        );
    }

    static Specification<Class> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Class_.branchUuid), branchUuid);
    }

    static Specification<Class> withClassStatus(@Nullable ClassStatusEnum status) {
        if (status == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(Class_.classStatus), status);
    }

    static Specification<Class> withTeacherUuid(@Nullable UUID teacherUuid) {
        if (teacherUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            ListJoin<Class, ClassSchedule> classScheduleJoin = root.join(Class_.schedule);
            return cb.or(
                    cb.equal(classScheduleJoin.get(ClassSchedule_.teacherUuid), teacherUuid),
                    cb.equal(classScheduleJoin.get(ClassSchedule_.foreignTeacherUuid), teacherUuid),
                    cb.equal(classScheduleJoin.get(ClassSchedule_.teachingAssistantUuid), teacherUuid)
            );
        };
    }

    Class findFirstByClassId(String classId);
}
