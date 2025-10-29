package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.ClassDTO;
import brk.mgmt.common.intf.enums.classes.ClassStatusEnum;
import brk.mgmt.persistence.jpa.entity.Class;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {ClassScheduleMapper.class})
public interface ClassMapper {

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "schedule", ignore = true)
    @Mapping(target = "branch", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "scheduleUpdateHistories", ignore = true)
    Class toClassEntity(ClassDTO classDTO);


    @Mapping(target = "branchName", source = "branch.branchName")
    @Mapping(target = "courseName", source = "course.courseName")
    @Mapping(target = "curriculum", ignore = true)
    @Mapping(target = "classProcess", ignore = true)
    ClassDTO toClassDTO(Class classEntity);

    @Mapping(target = "branchName", source = "classEntity.branch.branchName")
    @Mapping(target = "courseName", source = "classEntity.course.courseName")
    @Mapping(target = "schedule", expression = "java(classScheduleMapper.toClassScheduleDTOList(classEntity" +
            ".getSchedule(), statuses))")
    @Mapping(target = "curriculum", ignore = true)
    @Mapping(target = "classProcess", ignore = true)
    ClassDTO toClassDTOWithScheduleStatuses(Class classEntity, List<ClassStatusEnum> statuses);

    List<ClassDTO> toClassDTOList(List<Class> classes);

    default List<ClassDTO> toClassDTOListWithScheduleStatuses(List<Class> classes, List<ClassStatusEnum> statuses) {
        return classes.stream()
                .map(classEntity -> this.toClassDTOWithScheduleStatuses(classEntity, statuses))
                .toList();
    }
}
