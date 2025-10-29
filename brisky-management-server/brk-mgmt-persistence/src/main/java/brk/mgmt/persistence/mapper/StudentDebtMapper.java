package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.StudentDebtDTO;
import brk.mgmt.common.util.DateTimeUtil;
import brk.mgmt.persistence.jpa.entity.StudentDebt;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface StudentDebtMapper {
    @Mapping(target = "debtDates", expression = "java(toDebtDates(studentDebt.getDebtDates()))")
    @Mapping(target = "debtQuantity", ignore = true)
    StudentDebtDTO toStudentDebtDTO(StudentDebt studentDebt);

    List<StudentDebtDTO> toStudentDebtDTOList(List<StudentDebt> studentDebts);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "debtDates", expression = "java(toDebtDatesString(studentDebtDTO.getDebtDates()))")
    StudentDebt toStudentDebtEntity(StudentDebtDTO studentDebtDTO);

    default List<Date> toDebtDates(String debtDatesString) {
        DateTimeFormatter dft = DateTimeFormatter.ofPattern(DefaultConstant.DEFAULT_DATE_FORMAT);
        String dates = Optional.ofNullable(debtDatesString).orElse("")
                .replaceAll("\\[", "").replaceAll("]", "");
        if (StringUtils.isBlank(dates)) {
            return new ArrayList<>();
        }
        return Stream.of(dates.split(","))
                .map(date -> LocalDate.parse(date.trim(), dft))
                .map(DateTimeUtil::fromICTLocalDate)
                .toList();
    }

    default String toDebtDatesString(List<Date> debtDates) {
        DateTimeFormatter dft = DateTimeFormatter.ofPattern(DefaultConstant.DEFAULT_DATE_FORMAT);
        if (debtDates == null) {
            return null;
        }
        return String.join(",", debtDates
                .stream()
                .map(date -> DateTimeUtil.toICTLocalDate(date).format(dft))
                .toList()
                .toString());
    }
}
