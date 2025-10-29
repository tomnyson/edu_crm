package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.HolidayDTO;
import brk.mgmt.persistence.jpa.entity.Holiday;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface HolidayMapper {
    @Mapping(target = "excludedClassUuids", expression = "java(toExcludedClassUuids(holiday.getExcludedClassUuids()))")
    HolidayDTO toHolidayDTO(Holiday holiday);

    List<HolidayDTO> toHolidayDTOList(List<Holiday> holidays);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "excludedClassUuids", expression = "java(toExcludedClassUuidsString(holidayDTO.getExcludedClassUuids()))")
    Holiday toHolidayEntity(HolidayDTO holidayDTO);

    default List<UUID> toExcludedClassUuids(String excludedClassUuids) {
        String uuids = Optional.ofNullable(excludedClassUuids).orElse("")
                .replaceAll("\\[", "").replaceAll("]", "");
        if (StringUtils.isBlank(uuids)) {
            return new ArrayList<>();
        }
        return Stream.of(uuids.split(",")).map(String::trim).map(UUID::fromString).toList();
    }

    default String toExcludedClassUuidsString(List<UUID> excludedClassUuids) {
        if (excludedClassUuids == null) {
            return "";
        }
        return String.join(",", excludedClassUuids.toString());
    }
}
