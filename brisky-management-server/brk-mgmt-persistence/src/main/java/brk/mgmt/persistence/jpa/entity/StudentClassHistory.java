package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ScheduleUpdateTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentClassHistoryStatusEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.Date;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_student_class_history")
public class StudentClassHistory extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "class_uuid", nullable = false)
    UUID classUuid;

    @Column(name = "student_uuid", nullable = false)
    UUID studentUuid;

    @Column(name = "invoice_uuid")
    UUID invoiceUuid;

    @Column(name = "reference_uuid")
    UUID refUuid;

    @Column(name = "update_quantity")
    Integer updateQuantity = 0;

    @Column(name = "update_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ScheduleUpdateTypeEnum updateType;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    StudentClassHistoryStatusEnum status;

    @Column(name = "start_date")
    @Convert(converter = JPADateConverter.class)
    Date startDate;

    @Column(name = "end_date")
    @Convert(converter = JPADateConverter.class)
    Date endDate;

    String note;

    @ManyToOne
    @JoinColumn(name = "student_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Student student;

    @ManyToOne
    @JoinColumn(name = "class_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Class classEntity;
}
