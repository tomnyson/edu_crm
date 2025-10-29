package brk.mgmt.persistence.jpa.repository;

import brk.mgmt.common.intf.enums.classes.ClassAuditTypeEnum;
import brk.mgmt.persistence.jpa.entity.ClassAuditTrail;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClassAuditTrailRepository extends CrudRepository<ClassAuditTrail, UUID> {
    List<ClassAuditTrail> findAllByClassUuidAndObjectTypeOrderByFromDateAsc(UUID classUuid,
                                                                            ClassAuditTypeEnum objectType);

    ClassAuditTrail findFirstByClassUuidAndObjectTypeAndToDateIsNull(UUID classUuid,
                                                                               ClassAuditTypeEnum objectType);
}
