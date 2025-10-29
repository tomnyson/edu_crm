package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ClassroomStatusEnum;
import brk.mgmt.common.intf.enums.classes.ClassroomTypeEnum;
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
@Table(name = "brk_classroom")
public class Classroom extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "branch_uuid", nullable = false)
    UUID branchUuid;

    @Column(name = "classroom_id", unique = true, nullable = false)
    String classroomId;

    @Column(name = "classroom_name", nullable = false)
    String classroomName;

    @Column(name = "classroom_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassroomTypeEnum classroomType;

    String description;

    @Column(name = "classroom_status", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassroomStatusEnum status;
}
