package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassroomDTO;
import brk.mgmt.persistence.jpa.entity.Classroom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface ClassroomMapper {
    ClassroomDTO toClassroomDTO(Classroom classroom);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    Classroom toClassroomEntity(ClassroomDTO classroomDTO);
}
