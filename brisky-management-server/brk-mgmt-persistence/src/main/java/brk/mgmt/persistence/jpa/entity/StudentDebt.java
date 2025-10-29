package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.students.StudentDebtStatusEnum;
import brk.mgmt.common.intf.enums.students.StudentDebtTypeEnum;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_student_debt")
public class StudentDebt extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID branchUuid;

    @Column(name = "student_uuid", nullable = false)
    UUID studentUuid;

    @Column(name = "class_uuid", nullable = false)
    UUID classUuid;

    @Column(name = "student_schedule_uuid")
    UUID studentScheduleUuid;

    @Column(name = "invoice_uuid")
    UUID invoiceUuid;

    @Column(name = "debt_dates")
    String debtDates;

    @Enumerated(EnumType.STRING)
    @Column(name = "debt_type")
    StudentDebtTypeEnum debtType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    StudentDebtStatusEnum status;

    @Column(name = "note")
    String note;
}
