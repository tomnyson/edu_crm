package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ClassScheduleHistoryStatusEnum;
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
@Table(name = "brk_class_schedule_history")
public class ClassScheduleHistory extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "class_schedule_uuid", nullable = false)
    UUID classScheduleUuid;

    @Column(name = "student_uuid", nullable = false)
    UUID studentUuid;

    @Column(name = "student_schedule_uuid")
    UUID studentScheduleUuid;

    @Column(name = "schedule_date")
    @Convert(converter = JPADateConverter.class)
    Date scheduleDate;

    @Column(name = "absence_date")
    @Convert(converter = JPADateConverter.class)
    Date absenceDate;

    @Column(name = "makeup_date")
    @Convert(converter = JPADateConverter.class)
    Date makeupDate;

    @Column(name = "makeup_teacher_uuid")
    UUID makeupTeacherUuid;

    @Column(name = "origin_history_uuid")
    UUID originHistoryUuid;

    @Column(name = "history_status", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassScheduleHistoryStatusEnum historyStatus;

    String description;

    @ManyToOne
    @JoinColumn(name = "class_schedule_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    ClassSchedule classSchedule;

    @ManyToOne
    @JoinColumn(name = "student_schedule_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    StudentSchedule studentSchedule;

    @ManyToOne
    @JoinColumn(name = "student_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Student student;

    @ManyToOne
    @JoinColumn(name = "makeup_teacher_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Teacher teacher;
}
