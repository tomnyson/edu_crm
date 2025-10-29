package brk.mgmt.persistence.jpa.entity;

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
@MappedSuperclass
public abstract class BaseSchedule extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "classroom_uuid", nullable = false)
    UUID classroomUuid;

    @Column(name = "teacher_uuid", nullable = false)
    UUID teacherUuid;

    @Column(name = "time_slot", nullable = false)
    String timeSlot;

    @Column(name = "week_day", nullable = false)
    Integer weekDay;

    @Column(name = "start_date")
    @Convert(converter = JPADateConverter.class)
    Date startDate;

    @Column(name = "end_date")
    @Convert(converter = JPADateConverter.class)
    Date endDate;

    @Column(name = "description")
    String description;

    @ManyToOne
    @JoinColumn(name = "classroom_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Classroom classroom;

    @ManyToOne
    @JoinColumn(name = "teacher_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Teacher teacher;
}
