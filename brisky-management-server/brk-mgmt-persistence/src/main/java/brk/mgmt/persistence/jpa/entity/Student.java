package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.ReferralSourceTypeEnum;
import brk.mgmt.common.intf.enums.students.StudentStatusEnum;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_student")
public class Student extends BaseUser {
    @Column(name = "parent_uuid")
    UUID parentUuid;

    @Column(name = "parent2_uuid")
    UUID parent2Uuid;

    @Column(name = "completed_classes")
    Integer completedClasses;

    @Column(name = "registered_classes")
    Integer registeredClasses;

    @Column(name = "status_updated_at", nullable = false)
    LocalDateTime statusUpdatedAt;

    @Column(name = "referral_source")
    @Enumerated(EnumType.STRING)
    ReferralSourceTypeEnum referralSource;

    @Column(name = "entrance_test_result")
    String entranceTestResult;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    StudentStatusEnum status;

    String note;

    @Column(name = "sub_note")
    String subNote;

    @ManyToOne
    @JoinColumn(name = "parent_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    User parent;

    @ManyToOne
    @JoinColumn(name = "parent2_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    User parent2;
}
