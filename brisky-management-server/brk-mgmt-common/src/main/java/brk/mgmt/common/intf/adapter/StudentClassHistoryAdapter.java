package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;

import java.util.List;
import java.util.UUID;

public interface StudentClassHistoryAdapter {
    void addStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO);

    void addStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO, UUID invoiceUuid);

    void updateStudentInvoiceHistory(StudentClassHistoryDTO studentClassHistoryDTO, UUID invoiceUuid);

    void updateStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO);

    StudentClassHistoryDTO findStudentClassHistoryBy(UUID studentUuid, UUID refUuid);

    void updateInvoiceReferenceOfAllAddedSessionHistories(List<UUID> sessionAddedUuids, UUID invoiceRefUuid);
}
