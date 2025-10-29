package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.persistence.jpa.entity.StudentSchedule;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface StudentScheduleRepository extends CrudRepository<StudentSchedule, UUID> {

    List<StudentSchedule> findAllByClassScheduleUuidAndStudentUuidAndStatusIn(UUID classScheduleUuid,
                                                                              UUID studentUuid,
                                                                              List<StudentScheduleStatusEnum> statusEnums);

    List<StudentSchedule> findAllByClassScheduleUuidIn(List<UUID> classScheduleUuids);

    List<StudentSchedule> findAllByClassScheduleUuidInAndStatus(List<UUID> classScheduleUuids,
                                                                StudentScheduleStatusEnum status);

    List<StudentSchedule> findAllByStudentUuidAndStatusIn(UUID studentUuid, List<StudentScheduleStatusEnum> statusEnums);


    @Query("select sc from StudentSchedule sc where sc.classSchedule.classEntity.branchUuid = :branchUuid and " +
            "(sc.endDate between :startDate and :endDate) and sc.status in :statusEnums")
    List<StudentSchedule> findAllByBranchUuidAndEndDateBetweenAndStatusIn(@Param("branchUuid") UUID branchUuid,
                                                                          @Param("startDate") Date startDate,
                                                                          @Param("endDate") Date endDate,
                                                                          @Param("statusEnums") List<StudentScheduleStatusEnum> statusEnums);

    List<StudentSchedule> findAllByStudentUuidInAndStatus(Set<UUID> studentUuids,
                                                          StudentScheduleStatusEnum status);

    List<StudentSchedule> findAllByStudentUuidInAndStatusIn(List<UUID> studentUuids,
                                                            List<StudentScheduleStatusEnum> statuses);

    @Query("select sc from StudentSchedule sc where sc.classSchedule.classUuid = :classUuid")
    List<StudentSchedule> findAllByClassUuid(@Param("classUuid") UUID classUuid);

    @Query("select sc from StudentSchedule sc where sc.classSchedule.classUuid = :classUuid and sc.status in :statuses")
    List<StudentSchedule> findAllByClassUuidAndStatusIn(@Param("classUuid") UUID classUuid,
                                                        @Param("statuses") List<StudentScheduleStatusEnum> statuses);

    @Query("select sc from StudentSchedule sc where sc.classSchedule.classEntity.branchUuid = :branchUuid and sc.status in " +
            ":statuses")
    List<StudentSchedule> findAllByBranchUuidAndStatusIn(@Param("branchUuid") UUID branchUuid,
                                                         @Param("statuses") List<StudentScheduleStatusEnum> statuses);

    @Query("select sc from StudentSchedule sc where sc.classSchedule.classUuid = :classUuid and sc.studentUuid = " +
            ":studentUuid and sc.status in :statuses")
    List<StudentSchedule> findAllByClassUuidAndStudentUuidAndStatusIn(@Param("classUuid") UUID classUuid,
                                                                      @Param("studentUuid") UUID studentUuid,
                                                                      @Param("statuses") List<StudentScheduleStatusEnum> statuses);

    List<StudentSchedule> findAllByEndDateGreaterThanEqualAndStatusIn(Date date, List<StudentScheduleStatusEnum> statuses);
}
