package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.CourseDTO;
import brk.mgmt.persistence.jpa.entity.Course;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface CourseMapper {
    CourseDTO toCourseDTO(Course course);

    List<CourseDTO> toCourseDTOList(List<Course> courses);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    Course toCourseEntity(CourseDTO courseDTO);
}
