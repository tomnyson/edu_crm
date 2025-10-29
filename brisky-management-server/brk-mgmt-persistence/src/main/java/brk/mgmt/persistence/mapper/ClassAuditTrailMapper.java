package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassAuditTrailDTO;
import brk.mgmt.persistence.jpa.entity.ClassAuditTrail;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface ClassAuditTrailMapper {
    ClassAuditTrailDTO toClassAuditTrailDTO(ClassAuditTrail classAuditTrail);

    List<ClassAuditTrailDTO> toClassAuditTrailDTOList(List<ClassAuditTrail> classAuditTrails);
}
