package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.HolidayStatusEnum;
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
@Table(name = "brk_holiday")
public class Holiday extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "name", nullable = false)
    String name;

    @Column(name = "start_date", nullable = false)
    @Convert(converter = JPADateConverter.class)
    Date startDate;

    @Column(name = "end_date", nullable = false)
    @Convert(converter = JPADateConverter.class)
    Date endDate;

    @Column(name = "description")
    String description;

    @Column(name = "notification")
    String notification;

    // TODO rename column later (excluded_class_uuids)
    @Column(name = "excluded_schedule")
    String excludedClassUuids;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    HolidayStatusEnum status;
}
