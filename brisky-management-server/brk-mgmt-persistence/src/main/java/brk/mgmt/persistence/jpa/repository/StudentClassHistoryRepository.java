package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.Class_;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory_;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface StudentClassHistoryRepository extends CrudRepository<StudentClassHistory, UUID>, JpaSpecificationExecutor<StudentClassHistory> {

    static Specification<StudentClassHistory> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(StudentClassHistory_.classEntity);
            return cb.equal(rClass.get(Class_.branchUuid), branchUuid);
        };
    }

    static Specification<StudentClassHistory> withActiveStatus() {
        return (root, cq, cb) -> cb.equal(root.get(StudentClassHistory_.status), StudentClassHistoryStatusEnum.ACTIVE);
    }

    static Specification<StudentClassHistory> withClassUuid(@Nullable UUID classUuid) {
        if (classUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(StudentClassHistory_.classUuid), classUuid);
    }

    static Specification<StudentClassHistory> withStudentUuid(@Nullable UUID studentUuid) {
        if (studentUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(StudentClassHistory_.studentUuid), studentUuid);
    }

    static Specification<StudentClassHistory> withUpdateType(@Nullable ScheduleUpdateTypeEnum type) {
        if (type == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(StudentClassHistory_.updateType), type);
    }

    static Specification<StudentClassHistory> withUpdateTypes(@Nullable List<ScheduleUpdateTypeEnum> types) {
        if (types == null || types.isEmpty()) {
            return null;
        }
        return (root, cq, cb) -> root.get(StudentClassHistory_.updateType).in(types);
    }

    static Specification<StudentClassHistory> withStartDate(@Nullable Date date) {
        if (date == null) {
            return null;
        }
        Date startDate = DateTimeUtil.fromICTLocalDate(DateTimeUtil.toICTLocalDate(date));
        return (root, cq, cb) -> cb.equal(root.get(StudentClassHistory_.startDate), startDate);
    }

    static Specification<StudentClassHistory> withEndDateBetween(Date from, Date to) {
        return (root, cq, cb) -> cb.between(root.get(StudentClassHistory_.endDate), from, to);
    }

    List<StudentClassHistory> findAllByStudentUuid(UUID studentUuid);

    List<StudentClassHistory> findAllByInvoiceUuid(UUID invoiceUuid);

    StudentClassHistory findFirstByInvoiceUuidAndUpdateType(UUID invoiceUuid, ScheduleUpdateTypeEnum type);

    List<StudentClassHistory> findAllByStudentUuidAndUpdateTypeInAndStartDateNotNullAndEndDateAfter(UUID studentUuid,
                                                                                                    List<ScheduleUpdateTypeEnum> types,
                                                                                                    Date endDateFrom);

    List<StudentClassHistory> findAllByInvoiceUuidInAndStudentUuidAndUpdateTypeOrderByStartDateAsc(List<UUID> invoicesUuid,
                                                                                                   UUID studentUuid,
                                                                                                   ScheduleUpdateTypeEnum type);

    List<StudentClassHistory> findAllByInvoiceUuidInAndUpdateTypeInAndStartDateNotNull(List<UUID> invoiceUuids,
                                                                                       List<ScheduleUpdateTypeEnum> types);

    List<StudentClassHistory> findAllByStudentUuidAndClassUuid(UUID studentUuid, UUID classUuid);

    List<StudentClassHistory> findAllByStudentUuidAndClassUuidAndUpdateTypeIn(UUID studentUuid,
                                                                              UUID classUuid,
                                                                              List<ScheduleUpdateTypeEnum> types);

    StudentClassHistory findFirstByStudentUuidAndRefUuid(UUID studentUuid, UUID refUuid);

    @Query("select sch from StudentClassHistory sch where sch.classEntity.branchUuid = :branchUuid " +
            "and sch.updateType = :type and sch.startDate between :from and :to and sch.endDate between :from and :to")
    List<StudentClassHistory> findAllByBranchUuidAndUpdateTypeAndStartDateBetweenAndEndDateBetween(@Param("branchUuid") UUID branchUuid,
                                                                                                   @Param("type") ScheduleUpdateTypeEnum type,
                                                                                                   @Param("from") Date from,
                                                                                                   @Param("to") Date to);

    boolean existsByClassUuidAndStudentUuidAndUpdateTypeAndStartDateGreaterThanEqual(UUID classUuid,
                                                                                     UUID studentUuid,
                                                                                     ScheduleUpdateTypeEnum type,
                                                                                     Date startDate);
}
