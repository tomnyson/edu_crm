package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.CourseStatusEnum;
import brk.mgmt.common.intf.enums.classes.CourseTypeEnum;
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
@Table(name = "brk_course")
public class Course extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID branchUuid;

    @Column(name = "course_name", nullable = false)
    String courseName;

    @Column(name = "course_type", nullable = false)
    @Enumerated(EnumType.STRING)
    CourseTypeEnum courseType;

    @Column(name = "course_status", nullable = false)
    @Enumerated(EnumType.STRING)
    CourseStatusEnum status;
}
