package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.StoreDTO;
import brk.mgmt.persistence.jpa.entity.Store;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {PackageMapper.class})
public interface StoreMapper {
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "packageEntity", ignore = true)
    @Mapping(target = "histories", ignore = true)
    Store toStore(StoreDTO storeDTO);

    @Mapping(target = "packageValue", source = "packageEntity")
    StoreDTO fromStore(Store store);

    List<StoreDTO> fromStores(List<Store> stores);
}
