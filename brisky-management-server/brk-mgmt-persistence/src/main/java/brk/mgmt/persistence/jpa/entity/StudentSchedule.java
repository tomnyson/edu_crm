package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.students.StudentScheduleStatusEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_student_schedule")
public class StudentSchedule extends BaseSchedule {
    @Column(name = "class_schedule_uuid", nullable = false)
    UUID classScheduleUuid;

    @Column(name = "student_uuid", nullable = false)
    UUID studentUuid;

    @Column(name = "registered_quantity")
    Integer registeredQuantity = 0;

    @Column(name = "completed_quantity")
    Integer completedQuantity = 0;

    @Column(name = "loa_quantity")
    Integer loaQuantity = 0;

    @Column(name = "transfer_quantity")
    Integer transferQuantity = 0;

    @Column(name = "loa_effective_date")
    @Convert(converter = JPADateConverter.class)
    Date loaEffectiveDate;

    @Column(name = "old_end_date")
    @Convert(converter = JPADateConverter.class)
    Date oldEndDate;

    @Column(name = "student_schedule_status", nullable = false)
    @Enumerated(EnumType.STRING)
    StudentScheduleStatusEnum status;

    @ManyToOne
    @JoinColumn(name = "class_schedule_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    ClassSchedule classSchedule;

    @ManyToOne
    @JoinColumn(name = "student_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Student student;
}
