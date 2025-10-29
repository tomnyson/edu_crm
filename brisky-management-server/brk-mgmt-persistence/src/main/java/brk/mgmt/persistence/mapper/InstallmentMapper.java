package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.InstallmentDTO;
import brk.mgmt.persistence.jpa.entity.Installment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface InstallmentMapper {
    List<Installment> toInstallments(List<InstallmentDTO> installmentDTOList);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "invoice", ignore = true)
    Installment toInstallment(InstallmentDTO installmentDTO);

    List<InstallmentDTO> toInstallmentDTOList(List<Installment> installments);

    InstallmentDTO toInstallmentDTO(Installment installment);
}
