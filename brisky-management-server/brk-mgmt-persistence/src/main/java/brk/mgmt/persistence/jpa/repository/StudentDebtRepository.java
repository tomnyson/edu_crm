package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import brk.mgmt.persistence.jpa.entity.StudentDebt;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface StudentDebtRepository extends CrudRepository<StudentDebt, UUID> {
    List<StudentDebt> findAllByBranchUuidAndStatusAndDebtType(UUID branchuuid,
                                                              StudentDebtStatusEnum status,
                                                              StudentDebtTypeEnum debtType);

    List<StudentDebt> findAllByBranchUuidAndStatusAndStudentScheduleUuidIn(UUID branchuuid,
                                                                           StudentDebtStatusEnum status,
                                                                           Set<UUID> studentScheduleUuids);

    List<StudentDebt> findAllByBranchUuidAndInvoiceUuidInAndStatusAndDebtType(UUID branchuuid,
                                                                              List<UUID> invoiceUuids,
                                                                              StudentDebtStatusEnum status, StudentDebtTypeEnum debtType);

    List<StudentDebt> findAllByBranchUuidAndStatusAndStudentUuidAndClassUuid(UUID branchuuid,
                                                                             StudentDebtStatusEnum status,
                                                                             UUID studentUuid,
                                                                             UUID classUuid);

    boolean existsByClassUuidAndStudentUuidAndDebtTypeAndStatus(UUID classUuid,
                                                                UUID studentUuid,
                                                                StudentDebtTypeEnum debtType,
                                                                StudentDebtStatusEnum status);
}