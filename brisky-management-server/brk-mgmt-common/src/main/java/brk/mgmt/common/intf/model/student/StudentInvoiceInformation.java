package brk.mgmt.common.intf.model.student;

import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.dto.InvoiceDTO;
import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.common.intf.dto.StudentDTO;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;

@SuperBuilder
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StudentInvoiceInformation extends InvoiceDTO {
    Date startDate;
    Date endDate;
    Integer registeredSessions;
    Integer debtSessions;
    BigDecimal singlePrice;
    String courseName;
    BigDecimal debtAmount;
    PackageDTO packageValue;
    ClassDTO classValue;
    StudentDTO studentValue;

    public StudentInvoiceInformation(InvoiceDTO invoiceDTO) {
        this.setUuid(invoiceDTO.getUuid());
        this.setInvoiceId(invoiceDTO.getInvoiceId());
        this.setClassUuid(invoiceDTO.getClassUuid());
        this.setClassName(invoiceDTO.getClassName());
        this.setOriginPaymentUuid(invoiceDTO.getOriginPaymentUuid());
        this.setStudentUuid(invoiceDTO.getStudentUuid());
        this.setStudentName(invoiceDTO.getStudentName());
        this.setStatus(invoiceDTO.getStatus());
        this.setContractType(invoiceDTO.getContractType());
        this.setTotalAmount(invoiceDTO.getTotalAmount());
        this.setPaidAmount(invoiceDTO.getPaidAmount());
        this.setPaidDate(invoiceDTO.getPaidDate());
        this.setCurrency(invoiceDTO.getCurrency());
        this.setCreationDate(invoiceDTO.getCreationDate());
        this.setCompletedDate(invoiceDTO.getCompletedDate());
        this.setStudentStatus(invoiceDTO.getStudentStatus());
        this.setDebtNote(invoiceDTO.getDebtNote());
        this.setDebtNoteUuid(invoiceDTO.getDebtNoteUuid());
    }
}
