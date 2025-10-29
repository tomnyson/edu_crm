package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassTypeEnum;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassSchedule_;
import brk.mgmt.persistence.jpa.entity.Class_;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.time.DayOfWeek;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface ClassScheduleRepository extends CrudRepository<ClassSchedule, UUID>,
        JpaSpecificationExecutor<ClassSchedule> {

    static Specification<ClassSchedule> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(ClassSchedule_.classEntity);
            return cb.equal(rClass.get(Class_.branchUuid), branchUuid);
        };
    }

    static Specification<ClassSchedule> withActiveSchedule() {
        return (root, cq, cb) -> cb.equal(root.get(ClassSchedule_.status), ClassStatusEnum.ACTIVE);
    }

    static Specification<ClassSchedule> withinDateRange(@Nullable Date from, @Nullable Date to) {
        if (from == null && to == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Predicate fromPredicate = null;
            if (from != null) {
                fromPredicate = cb.or(
                        cb.lessThanOrEqualTo(root.get(ClassSchedule_.startDate), to),
                        cb.isNull(root.get(ClassSchedule_.startDate))
                );
            }
            Predicate toPredicate = null;
            if (to != null) {
                toPredicate = cb.or(
                        cb.greaterThanOrEqualTo(root.get(ClassSchedule_.endDate), from),
                        cb.isNull(root.get(ClassSchedule_.endDate))
                );
            }
            return cb.and(fromPredicate, toPredicate);
        };
    }

    static Specification<ClassSchedule> withWeekDay(@Nullable DayOfWeek weekDay) {
        if (weekDay == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(ClassSchedule_.weekDay), weekDay.getValue());
    }

    static Specification<ClassSchedule> withTeacherUuid(@Nullable UUID teacherUuid) {
        if (teacherUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.or(
                cb.equal(root.get(ClassSchedule_.teacherUuid), teacherUuid),
                cb.equal(root.get(ClassSchedule_.foreignTeacherUuid), teacherUuid),
                cb.equal(root.get(ClassSchedule_.teachingAssistantUuid), teacherUuid)
        );
    }

    static Specification<ClassSchedule> withClassUuid(@Nullable UUID classUuid) {
        if (classUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(ClassSchedule_.classUuid), classUuid);
    }

    static Specification<ClassSchedule> withCourseUuid(@Nullable UUID courseUuid) {
        if (courseUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(ClassSchedule_.classEntity);
            return cb.equal(rClass.get(Class_.courseUuid), courseUuid);
        };
    }

    static Specification<ClassSchedule> withClassroomUuid(@Nullable UUID classroomUuid) {
        if (classroomUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(ClassSchedule_.classroomUuid), classroomUuid);
    }

    static Specification<ClassSchedule> withClassType(@Nullable ClassTypeEnum classType) {
        if (classType == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(ClassSchedule_.classEntity);
            return cb.equal(rClass.get(Class_.classType), classType);
        };
    }

    List<ClassSchedule> findAllByClassUuidAndStatus(UUID classUuid, ClassStatusEnum status);

    List<ClassSchedule> findAllByClassUuidAndUuidIn(UUID classUuid, List<UUID> uuids);

    @Query("select cs.uuid from ClassSchedule cs where cs.classEntity.branchUuid = :branchUuid and cs.status = 'ACTIVE'")
    List<UUID> findAllActiveScheduleUuidsByBranchUuid(@Param("branchUuid") UUID branchUuid);


    @Query("select cs.uuid from ClassSchedule cs where cs.classEntity.classStatus = 'ON_HOLD'")
    List<UUID> findAllOnHoldScheduleUuids();
}
