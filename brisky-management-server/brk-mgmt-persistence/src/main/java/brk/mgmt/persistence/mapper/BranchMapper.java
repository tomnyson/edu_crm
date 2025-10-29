package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.BranchDTO;
import brk.mgmt.persistence.jpa.entity.Branch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface BranchMapper {
    BranchDTO toBranchDTO(Branch branch);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    Branch toBranchEntity(BranchDTO branchDTO);
}
