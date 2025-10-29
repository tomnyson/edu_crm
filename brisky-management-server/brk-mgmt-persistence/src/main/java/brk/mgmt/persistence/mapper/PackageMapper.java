package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.PackageDTO;
import brk.mgmt.persistence.jpa.entity.Package;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {ClassScheduleMapper.class})
public interface PackageMapper {

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    Package toPackageEntity(PackageDTO packageDTO);

    List<Package> toPackageEntityList(List<PackageDTO> packageDTOList);

    PackageDTO toPackageDTO(Package packageEntity);

    List<PackageDTO> toPackageDTOList(List<Package> packages);
}
