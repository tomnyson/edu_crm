package brk.mgmt.common.intf.dto;

import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassAuditTrailDTO {
    UUID uuid;
    UUID classUuid;
    ClassAuditTypeEnum objectType;
    UUID objectUuid;
    String objectId;
    UUID entityRefUuid;
    java.lang.Class<?> entityRefClazz;
    Date fromDate;
    Date toDate;
    String description;
}
