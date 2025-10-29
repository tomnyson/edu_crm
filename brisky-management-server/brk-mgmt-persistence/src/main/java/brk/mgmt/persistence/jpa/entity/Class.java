package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassTypeEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UuidGenerator;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_class")
public class Class extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID branchUuid;

    @Column(name = "course_uuid", nullable = false)
    UUID courseUuid;

    @Column(name = "class_id", unique = true, nullable = false)
    String classId;

    @Column(name = "class_name", nullable = false)
    String className;

    @Column(name = "class_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassTypeEnum classType;

    @Column(name = "class_age_level")
    String classAgeLevel;

    @Column(name = "start_date")
    @Convert(converter = JPADateConverter.class)
    Date startDate;

    @Column(name = "end_date")
    @Convert(converter = JPADateConverter.class)
    Date endDate;

    @Column(name = "class_status", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassStatusEnum classStatus;

    @OneToMany(mappedBy = "classEntity", fetch = FetchType.EAGER)
    List<ClassSchedule> schedule;

    @OneToMany(mappedBy = "classEntity")
    List<StudentClassHistory> scheduleUpdateHistories;

    @ManyToOne
    @JoinColumn(name = "branch_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Branch branch;

    @ManyToOne
    @JoinColumn(name = "course_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Course course;
}
