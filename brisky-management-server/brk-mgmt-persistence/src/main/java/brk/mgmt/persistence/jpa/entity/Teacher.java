package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.UserStatusEnum;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_teacher")
public class Teacher extends BaseUser {
    @Column(name = "native_language")
    String nativeLanguage;

    @Column(name = "fluent_languages")
    String fluentLanguages;

    @Column(name = "teacher_schedule_color")
    String teacherScheduleColor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    UserStatusEnum status;
}
