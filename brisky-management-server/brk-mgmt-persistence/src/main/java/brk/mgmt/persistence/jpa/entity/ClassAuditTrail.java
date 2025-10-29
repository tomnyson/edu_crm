package brk.mgmt.persistence.jpa.entity;

import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import brk.mgmt.persistence.jpa.converter.EntityClazzConverter;
import brk.mgmt.persistence.jpa.converter.JPADateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "brk_class_audit_trail")
public class ClassAuditTrail extends AuditableBaseEntity {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "uuid", updatable = false, nullable = false)
    UUID uuid;

    @Column(name = "class_uuid", nullable = false)
    UUID classUuid;

    @Column(name = "object_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ClassAuditTypeEnum objectType;

    @Column(name = "object_uuid")
    UUID objectUuid;

    @Column(name = "object_id")
    String objectId;

    @Column(name = "entity_reference_uuid")
    UUID entityRefUuid;

    @Column(name = "entity_reference_name")
    @Convert(converter = EntityClazzConverter.class)
    java.lang.Class<?> entityRefClazz;

    @Column(name = "from_date")
    @Convert(converter = JPADateConverter.class)
    Date fromDate;

    @Column(name = "to_date")
    @Convert(converter = JPADateConverter.class)
    Date toDate;

    String description;
}
