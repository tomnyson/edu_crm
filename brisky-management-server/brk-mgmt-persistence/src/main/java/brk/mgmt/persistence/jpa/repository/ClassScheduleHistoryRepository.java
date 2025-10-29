package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassSearchTypeEnum;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.Class;
import brk.mgmt.persistence.jpa.entity.ClassSchedule;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory;
import brk.mgmt.persistence.jpa.entity.ClassScheduleHistory_;
import brk.mgmt.persistence.jpa.entity.ClassSchedule_;
import brk.mgmt.persistence.jpa.entity.Class_;
import brk.mgmt.persistence.jpa.entity.Student;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import brk.mgmt.persistence.jpa.entity.StudentSchedule_;
import brk.mgmt.persistence.jpa.entity.Student_;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ClassScheduleHistoryRepository extends CrudRepository<ClassScheduleHistory, UUID>, JpaSpecificationExecutor<ClassScheduleHistory> {

    static Specification<ClassScheduleHistory> withBranchUuid(@Nullable UUID branchUuid) {
        if (branchUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(ClassScheduleHistory_.classSchedule).get(ClassSchedule_.classEntity);
            return cb.equal(rClass.get(Class_.branchUuid), branchUuid);
        };
    }

    static Specification<ClassScheduleHistory> withClassUuid(@Nullable UUID classUuid) {
        if (classUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<ClassSchedule> rClassSchedule = root.get(ClassScheduleHistory_.classSchedule);
            return cb.equal(rClassSchedule.get(ClassSchedule_.classUuid), classUuid);
        };
    }

    static Specification<ClassScheduleHistory> withStudentUuid(@Nullable UUID studentUuid) {
        if (studentUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(ClassScheduleHistory_.studentUuid), studentUuid);
    }

    static Specification<ClassScheduleHistory> withTeacherUuid(@Nullable UUID teacherUuid) {
        if (teacherUuid == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Path<ClassSchedule> rClassSchedule = root.get(ClassScheduleHistory_.classSchedule);
            return cb.or(
                    cb.equal(rClassSchedule.get(ClassSchedule_.teacherUuid), teacherUuid),
                    cb.equal(rClassSchedule.get(ClassSchedule_.foreignTeacherUuid), teacherUuid),
                    cb.equal(rClassSchedule.get(ClassSchedule_.teachingAssistantUuid), teacherUuid)
            );
        };
    }

    static Specification<ClassScheduleHistory> withinDays(@Nullable LocalDateTime startTime, @Nullable LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return null;
        }
        Date startOfDay = Date.from(startTime.atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
        Date endOfDay = Date.from(endTime.atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
        return (root, cq, cb) -> cb.and(
                cb.greaterThanOrEqualTo(root.get(ClassScheduleHistory_.scheduleDate), startOfDay),
                cb.lessThanOrEqualTo(root.get(ClassScheduleHistory_.scheduleDate), endOfDay)
        );
    }

    static Specification<ClassScheduleHistory> withClassSearchType(@Nullable ClassSearchTypeEnum classSearchType) {
        if (classSearchType == null || classSearchType == ClassSearchTypeEnum.ALL) {
            return null;
        }
        ZonedDateTime currentDateTime = LocalDateTime.now()
                .with(LocalTime.MIN)
                .atZone(DefaultConstant.DEFAULT_ICT_ZONE);
        Date currentDate = Date.from(currentDateTime.toInstant());
        Date yesterday = Date.from(currentDateTime.minusDays(1).toInstant());
        return (root, cq, cb) -> {
            switch (classSearchType) {
                case TODAY -> {
                    return cb.equal(root.get(ClassScheduleHistory_.scheduleDate), currentDate);
                }
                case YESTERDAY -> {
                    return cb.equal(root.get(ClassScheduleHistory_.scheduleDate), yesterday);
                }
                default -> {
                    return cb.lessThan(root.get(ClassScheduleHistory_.scheduleDate), currentDate);
                }
            }
        };
    }

    static Specification<ClassScheduleHistory> withClassScheduleUuid(@Nullable UUID classScheduleUuid) {
        if (classScheduleUuid == null) {
            return null;
        }
        return (root, cq, cb) -> cb.equal(root.get(ClassScheduleHistory_.classScheduleUuid), classScheduleUuid);
    }

    static Specification<ClassScheduleHistory> withStatuses(@Nullable List<ClassScheduleHistoryStatusEnum> statuses) {
        if (statuses == null) {
            return null;
        }
        return (root, cq, cb) -> root.get(ClassScheduleHistory_.historyStatus).in(statuses);
    }

    static Specification<ClassScheduleHistory> withActiveSchedule() {
        return (root, cq, cb) -> {
            Path<StudentSchedule> rStudentSchedule = root.get(ClassScheduleHistory_.studentSchedule);
            return cb.or(
                    cb.isNull(root.get(ClassScheduleHistory_.studentScheduleUuid)),
                    cb.not(rStudentSchedule.get(StudentSchedule_.status).in(List.of(StudentScheduleStatusEnum.STUDENT_SKIP_CLASS
// TODO temporary disabled => has to show histories until student inactive date
//                                    , StudentScheduleStatusEnum.STUDENT_INACTIVE
                    )))
            );
        };
    }

    static Specification<ClassScheduleHistory> withActiveStudents() {
        return (root, cq, cb) -> {
            // Show all students in attendance, including STD_NEW and STD_LIM.
            // We no longer exclude by Student.status.
            return cb.conjunction();
        };
    }

    static Specification<ClassScheduleHistory> withActiveClass() {
        return (root, cq, cb) -> {
            Path<Class> rClass = root.get(ClassScheduleHistory_.classSchedule).get(ClassSchedule_.classEntity);
            Path<StudentSchedule> rStudentSchedule = root.get(ClassScheduleHistory_.studentSchedule);
            return cb.or(
                    cb.equal(rClass.get(Class_.classStatus), ClassStatusEnum.ACTIVE),
                    // only show none-debt schedule
                    cb.and(
                            cb.equal(rClass.get(Class_.classStatus), ClassStatusEnum.ON_HOLD),
                            rStudentSchedule.get(StudentSchedule_.status).in(List.of(StudentScheduleStatusEnum.STUDENT_TRIAL,
                                    StudentScheduleStatusEnum.STUDENT_LEARNING, StudentScheduleStatusEnum.STUDENT_COMPLETED))
                    ),
                    // only show past days of INACTIVE classes
                    cb.and(
                            cb.equal(rClass.get(Class_.classStatus), ClassStatusEnum.INACTIVE),
                            cb.lessThanOrEqualTo(root.get(ClassScheduleHistory_.scheduleDate), new Date())
                    )

            );
        };
    }

    static Specification<ClassScheduleHistory> withinDateRange(@Nullable Date from, @Nullable Date to) {
        if (from == null && to == null) {
            return null;
        }
        return (root, cq, cb) -> {
            Predicate fromPredicate = null;
            if (from != null) {
                Date startOfDay =
                        Date.from(DateTimeUtil.toICTLocalDate(from).atStartOfDay().atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
                fromPredicate = cb.greaterThanOrEqualTo(root.get(ClassScheduleHistory_.scheduleDate), startOfDay);
            }
            Predicate toPredicate = null;
            if (to != null) {
                Date endOfDay =
                        Date.from(DateTimeUtil.toICTLocalDate(to).atTime(LocalTime.MAX).atZone(DefaultConstant.DEFAULT_ICT_ZONE).toInstant());
                toPredicate = cb.lessThanOrEqualTo(root.get(ClassScheduleHistory_.scheduleDate), endOfDay);
            }
            return cb.and(fromPredicate, toPredicate);
        };
    }

    List<ClassScheduleHistory> findAllByUuidIn(List<UUID> uuids);

    @Query("select ch from ClassScheduleHistory ch where ch.studentUuid = :studentUuid " +
            "and ch.classSchedule.status = 'ACTIVE' " +
            "and ch.classSchedule.classUuid = :classUuid and ch.studentSchedule.status in :scheduleStatuses " +
            "and ch.historyStatus in :statuses " +
            "and ch.scheduleDate <= :beforeDate " +
            "order by ch.scheduleDate asc")
    List<ClassScheduleHistory> findAllByStudentUuidAndActiveClassAndScheduleStatusInAndHistoryStatusInAndBefore(@Param("studentUuid") UUID studentUuid,
                                                                                                                @Param("classUuid") UUID classUuid,
                                                                                                                @Param("scheduleStatuses") List<StudentScheduleStatusEnum> scheduleStatuses,
                                                                                                                @Param("statuses") List<ClassScheduleHistoryStatusEnum> statuses,
                                                                                                                @Param("beforeDate") Date beforeDate);

    @Query("select ch from ClassScheduleHistory ch where ch.studentUuid = :studentUuid " +
            "and ch.classSchedule.status = 'ACTIVE' " +
            "and ch.classSchedule.classUuid = :classUuid " +
            "and ch.historyStatus in :statuses " +
            "and ch.scheduleDate >= :fromDate and ch.scheduleDate <= :toDate " +
            "order by ch.scheduleDate asc")
    List<ClassScheduleHistory> findAllByStudentUuidAndActiveClassAndHistoryStatusInAndBetween(@Param("studentUuid") UUID studentUuid,
                                                                                              @Param("classUuid") UUID classUuid,
                                                                                              @Param("statuses") List<ClassScheduleHistoryStatusEnum> statuses,
                                                                                              @Param("fromDate") Date fromDate,
                                                                                              @Param("toDate") Date toDate);

    @Query("select ch from ClassScheduleHistory ch where ch.studentUuid = :studentUuid " +
            "and ch.classSchedule.status = 'ACTIVE' " +
            "and ch.classSchedule.classUuid = :classUuid and ch.studentSchedule.status in :scheduleStatuses " +
            "and ch.historyStatus in :statuses " +
            "and ch.scheduleDate >= :fromDate and ch.scheduleDate <= :toDate " +
            "order by ch.scheduleDate asc")
    List<ClassScheduleHistory> findAllByStudentUuidAndActiveClassAndScheduleStatusInAndHistoryStatusInAndBetween(@Param(
            "studentUuid") UUID studentUuid,
                                                                                                                 @Param("classUuid") UUID classUuid,
                                                                                                                 @Param("scheduleStatuses") List<StudentScheduleStatusEnum> scheduleStatuses,
                                                                                                                 @Param("statuses") List<ClassScheduleHistoryStatusEnum> statuses,
                                                                                                                 @Param("fromDate") Date fromDate,
                                                                                                                 @Param("toDate") Date toDate);

    List<ClassScheduleHistory> findAllByScheduleDateBetweenAndHistoryStatusIn(Date startDate, Date endDate,
                                                                              List<ClassScheduleHistoryStatusEnum> statuses);

    List<ClassScheduleHistory> findAllByHistoryStatus(ClassScheduleHistoryStatusEnum status);

    @Query("select ch from ClassScheduleHistory ch where ch.scheduleDate between :startDate and :endDate " +
            "and ch.classSchedule.classUuid not in :excludedClassUuids")
    List<ClassScheduleHistory> findAllByScheduleDateBetweenAndClassUuidNotIn(@Param("startDate") Date startDate,
                                                                             @Param("endDate") Date endDate,
                                                                             @Param("excludedClassUuids") Set<UUID> excludedClassUuids);

    @Query("select ch from ClassScheduleHistory ch where ch.scheduleDate between :startDate and :endDate " +
            "and ch.classSchedule.classUuid = :classUuid and ch.historyStatus != 'ABORTED'")
    List<ClassScheduleHistory> findAllByScheduleDateBetweenAndClassUuid(@Param("startDate") Date startDate,
                                                                        @Param("endDate") Date endDate,
                                                                        @Param("classUuid") UUID classUuid);

    @Query("select ch from ClassScheduleHistory ch where ch.scheduleDate between :startDate and :endDate")
    List<ClassScheduleHistory> findAllByScheduleDateBetween(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    List<ClassScheduleHistory> findAllByClassScheduleUuidAndStudentUuidAndScheduleDateGreaterThanEqual(UUID classScheduleUuid,
                                                                                                       UUID studentUuid,
                                                                                                       Date startDate);

    List<ClassScheduleHistory> findAllByClassScheduleUuidAndStudentUuidAndScheduleDateGreaterThanEqualAndHistoryStatusNotIn(UUID classScheduleUuid,
                                                                                                                            UUID studentUuid,
                                                                                                                            Date startDate,
                                                                                                                            List<ClassScheduleHistoryStatusEnum> excludedStatuses);

    @Query("select ch from ClassScheduleHistory ch where ch.classSchedule.classUuid = :classUuid and ch.studentUuid = :studentUuid " +
            "and (ch.scheduleDate between :startDate and :endDate) order by ch.scheduleDate asc")
    List<ClassScheduleHistory> findAllByClassUuidAndStudentUuidAndScheduleDateBetween(@Param("classUuid") UUID classUuid,
                                                                                      @Param("studentUuid") UUID studentUuid,
                                                                                      @Param("startDate") Date startDate,
                                                                                      @Param("endDate") Date endDate);

    @Query("select ch from ClassScheduleHistory ch where ch.classSchedule.classUuid = :classUuid and ch.studentUuid = :studentUuid " +
            "and ch.scheduleDate = :scheduleDate")
    ClassScheduleHistory findFirstByClassUuidAndStudentUuidAndScheduleDateEquals(@Param("classUuid") UUID classUuid,
                                                                                 @Param("studentUuid") UUID studentUuid,
                                                                                 @Param("scheduleDate") Date scheduleDate);

    ClassScheduleHistory findFirstByClassScheduleUuidAndStudentUuidOrderByScheduleDateDesc(UUID classScheduleUuid,
                                                                                           UUID studentUuid);

    @Query("select ch from ClassScheduleHistory ch where ch.classSchedule.classUuid = :classUuid and ch.studentUuid = :studentUuid " +
            "and ch.historyStatus in :statuses order by ch.scheduleDate desc")
    List<ClassScheduleHistory> findByClassUuidAndStudentUuidAndHistoryStatusInOrderByScheduleDateDesc(@Param(
            "classUuid") UUID classUuid,
                                                                                                      @Param("studentUuid") UUID studentUuid,
                                                                                                      @Param("statuses") List<ClassScheduleHistoryStatusEnum> statuses);

    List<ClassScheduleHistory> findAllByClassScheduleUuidAndScheduleDateGreaterThanEqual(UUID classScheduleUuid,
                                                                                         Date startDate);

    List<ClassScheduleHistory> findAllByClassScheduleUuidInAndScheduleDateBetweenAndHistoryStatusNot(List<UUID> classScheduleUuids,
                                                                                                     Date startDate,
                                                                                                     Date endDate,
                                                                                                     ClassScheduleHistoryStatusEnum excludedHistoryStatus);

    boolean existsByStudentUuidAndClassScheduleUuidAndScheduleDate(UUID studentUuid, UUID classScheduleUuid, Date scheduleDate);

    void deleteAllByClassScheduleUuidInAndScheduleDateGreaterThanEqual(List<UUID> classScheduleUuids, Date fromDate);
}
