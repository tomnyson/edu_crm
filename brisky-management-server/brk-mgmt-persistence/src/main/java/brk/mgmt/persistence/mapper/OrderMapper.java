package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.OrderDTO;
import brk.mgmt.persistence.jpa.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {InvoiceMapper.class})
public interface OrderMapper {
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "packageEntity", ignore = true)
    @Mapping(target = "classEntity", ignore = true)
    @Mapping(target = "invoice", ignore = true)
    Order toOrder(OrderDTO orderDTO);
}
