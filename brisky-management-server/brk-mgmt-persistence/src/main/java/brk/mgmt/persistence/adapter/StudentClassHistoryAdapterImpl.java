package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.StudentClassHistoryAdapter;
import brk.mgmt.common.intf.dto.StudentClassHistoryDTO;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import brk.mgmt.persistence.jpa.entity.Invoice;
import brk.mgmt.persistence.jpa.entity.StudentClassHistory;
import brk.mgmt.persistence.jpa.repository.InvoiceRepository;
import brk.mgmt.persistence.jpa.repository.StudentClassHistoryRepository;
import brk.mgmt.persistence.mapper.StudentClassHistoryMapper;
import jakarta.persistence.NoResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentClassHistoryAdapterImpl implements StudentClassHistoryAdapter {
    StudentClassHistoryRepository studentClassHistoryRepository;
    StudentClassHistoryMapper studentClassHistoryMapper;

    InvoiceRepository invoiceRepository;

    @Override
    public void addStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO) {
        StudentClassHistory history = studentClassHistoryMapper.toStudentClassHistory(studentClassHistoryDTO);
        List<UUID> invoiceUuids =
                invoiceRepository.findInvoicesByStudentUuidAndClassUuidOrderByCreationTimeDesc(studentClassHistoryDTO.getStudentUuid(),
                                studentClassHistoryDTO.getClassUuid()).stream()
                        .map(Invoice::getUuid)
                        .toList();
        if (!invoiceUuids.isEmpty()) {
            // add history to current active (latest creationDate) invoice
            history.setInvoiceUuid(invoiceUuids.get(0));
        }
        history.setStatus(StudentClassHistoryStatusEnum.ACTIVE);
        studentClassHistoryRepository.save(history);
    }

    @Override
    public void addStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO, UUID invoiceUuid) {
        StudentClassHistory history = studentClassHistoryMapper.toStudentClassHistory(studentClassHistoryDTO);
        history.setInvoiceUuid(invoiceUuid);
        history.setStatus(StudentClassHistoryStatusEnum.ACTIVE);
        studentClassHistoryRepository.save(history);
    }

    @Override
    public void updateStudentInvoiceHistory(StudentClassHistoryDTO studentClassHistoryDTO, UUID invoiceUuid) {
        StudentClassHistory history = studentClassHistoryMapper.toStudentClassHistory(studentClassHistoryDTO);
        StudentClassHistoryDTO studentClassHistory =
                this.findStudentClassHistoryBy(studentClassHistoryDTO.getStudentUuid(),
                        studentClassHistoryDTO.getRefUuid());
        // add new in case of no history finding
        if (studentClassHistory != null) {
            history.setUuid(studentClassHistory.getUuid());
        }
        history.setInvoiceUuid(invoiceUuid);
        studentClassHistoryRepository.save(history);
    }

    @Override
    public StudentClassHistoryDTO findStudentClassHistoryBy(UUID studentUuid, UUID refUuid) {
        StudentClassHistory studentClassHistory =
                studentClassHistoryRepository.findFirstByStudentUuidAndRefUuid(studentUuid, refUuid);
        return studentClassHistoryMapper.toStudentClassHistoryDTO(studentClassHistory);
    }

    @Override
    public void updateInvoiceReferenceOfAllAddedSessionHistories(List<UUID> sessionAddedUuids, UUID invoiceRefUuid) {
        List<StudentClassHistory> studentClassHistories =
                IterableUtils.toList(studentClassHistoryRepository.findAllById(sessionAddedUuids));
        studentClassHistories.forEach(sch -> sch.setInvoiceUuid(invoiceRefUuid));
        studentClassHistoryRepository.saveAll(studentClassHistories);
    }

    @Override
    public void updateStudentClassHistory(StudentClassHistoryDTO studentClassHistoryDTO) {
        StudentClassHistory history =
                studentClassHistoryRepository.findById(studentClassHistoryDTO.getUuid()).orElse(null);
        if (history == null) {
            log.error("No result found for studentClassHistory with uuid {}", studentClassHistoryDTO.getUuid());
            throw new NoResultException("History does not found!");
        }

        if (studentClassHistoryDTO.getRefUuid() != null) {
            history.setRefUuid(studentClassHistoryDTO.getRefUuid());
        }

        if (studentClassHistoryDTO.getInvoiceUuid() != null) {
            history.setInvoiceUuid(studentClassHistoryDTO.getInvoiceUuid());
        }

        if (studentClassHistoryDTO.getUpdateQuantity() != null) {
            history.setUpdateQuantity(studentClassHistoryDTO.getUpdateQuantity());
        }

        if (studentClassHistoryDTO.getStartDate() != null) {
            history.setStartDate(studentClassHistoryDTO.getStartDate());
        }

        if (studentClassHistoryDTO.getEndDate() != null) {
            history.setEndDate(studentClassHistoryDTO.getEndDate());
        }

        if (studentClassHistoryDTO.getNote() != null) {
            history.setNote(studentClassHistoryDTO.getNote());
        }

        if (studentClassHistoryDTO.getStatus() != null) {
            history.setStatus(studentClassHistoryDTO.getStatus());
        }

        studentClassHistoryRepository.save(history);
    }
}
