package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "brk_class_schedule")
public class ClassSchedule extends BaseSchedule {
    @Column(name = "class_uuid", nullable = false)
    UUID classUuid;

    @Column(name = "teacher_time_slot")
    String teacherTimeSlot;

    @Column(name = "teacher_effective_date")
    @Convert(converter = JPADateConverter.class)
    Date teacherEffectiveDate;

    @Column(name = "foreign_teacher_uuid")
    UUID foreignTeacherUuid;

    @Column(name = "foreign_teacher_time_slot")
    String foreignTeacherTimeSlot;

    @Column(name = "foreign_teacher_effective_date")
    @Convert(converter = JPADateConverter.class)
    Date foreignTeacherEffectiveDate;

    @Column(name = "teaching_assistant_uuid")
    UUID teachingAssistantUuid;

    @Column(name = "teaching_assistant_time_slot")
    String teachingAssistantTimeSlot;

    @Column(name = "teaching_assistant_effective_date")
    @Convert(converter = JPADateConverter.class)
    Date teachingAssistantEffectiveDate;

    @Column(name = "reviewer_uuid")
    UUID reviewerUuid;

    @Column(name = "reviewer_effective_date")
    @Convert(converter = JPADateConverter.class)
    Date reviewerEffectiveDate;

    // TODO remove columns
//    @Column(name = "learning_quantity")
//    Integer learningQuantity = 0;
//    @Column(name = "trial_quantity")
//    Integer trialQuantity = 0;
//    @Column(name = "in_debt_quantity")
//    Integer inDebtQuantity = 0;
//    @Column(name = "loa_quantity")
//    Integer loaQuantity = 0;
//    @Column(name = "skip_quantity")
//    Integer skipQuantity = 0;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    ClassStatusEnum status;

    @ManyToOne
    @JoinColumn(name = "class_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Class classEntity;

    @ManyToOne
    @JoinColumn(name = "foreign_teacher_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Teacher foreignTeacher;

    @ManyToOne
    @JoinColumn(name = "teaching_assistant_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Teacher teachingAssistant;

    @ManyToOne
    @JoinColumn(name = "reviewer_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    Teacher reviewer;

    @OneToMany(mappedBy = "classSchedule")
    List<StudentSchedule> studentSchedules;
}
