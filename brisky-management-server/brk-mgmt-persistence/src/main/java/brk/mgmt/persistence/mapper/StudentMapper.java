package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.StudentDTO;
import brk.mgmt.persistence.jpa.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, uses = {UserMapper.class})
public interface StudentMapper extends BaseUserMapper {
    @Mapping(target = "retryTimes", ignore = true)
    @Mapping(target = "schedule", ignore = true)
    @Mapping(target = "parent", source = "student.parent")
    @Mapping(target = "parent2", source = "student.parent2")
    @Mapping(target = "roles", expression = "java(toUserRoleList(student.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuids(student.getBranchUuids()))")
    StudentDTO toStudentDTO(Student student);

    List<StudentDTO> toStudentDTOList(List<Student> students);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "parent2", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserEntityRoles(studentDTO.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuidListString(studentDTO.getBranchUuids()))")
    Student toStudentEntity(StudentDTO studentDTO);

    List<Student> toStudentEntityList(List<StudentDTO> studentDTOList);
}
