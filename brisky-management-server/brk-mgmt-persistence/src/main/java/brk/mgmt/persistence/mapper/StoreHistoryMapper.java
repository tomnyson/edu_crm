package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.StoreHistoryDTO;
import brk.mgmt.persistence.jpa.entity.StoreHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface StoreHistoryMapper {
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "user", ignore = true)
    StoreHistory toStoreHistory(StoreHistoryDTO storeHistoryDTO);

    StoreHistoryDTO fromStoreHistory(StoreHistory storeHistory);

    List<StoreHistoryDTO> fromStores(List<StoreHistory> storeHistories);
}
