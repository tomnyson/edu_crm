package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.persistence.jpa.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface TeacherMapper extends BaseUserMapper {
    @Mapping(target = "retryTimes", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserRoleList(teacher.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuids(teacher.getBranchUuids()))")
    TeacherDTO toTeacherDTO(Teacher teacher);

    List<TeacherDTO> toTeacherDTOList(List<Teacher> teacher);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserEntityRoles(teacherDTO.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuidListString(teacherDTO.getBranchUuids()))")
    Teacher toTeacherEntity(TeacherDTO teacherDTO);

    List<Teacher> toTeacherEntityList(List<TeacherDTO> teacherDTOList);

    @Mapping(target = "roles", expression = "java(toUserRoleList(teacher.getRoles()))")
    @Mapping(target = "departments", expression = "java(toDepartments(teacher.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuids(teacher.getBranchUuids()))")
    StaffInformation fromTeacher(Teacher teacher);

    List<StaffInformation> fromTeachers(List<Teacher> teacher);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "fluentLanguages", ignore = true)
    @Mapping(target = "nativeLanguage", expression = "java(getNativeLanguage(staffInformation.getRoles()))")
    @Mapping(target = "roles", expression = "java(toUserEntityRoles(staffInformation.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuidListString(staffInformation.getBranchUuids()))")
    Teacher fromStaffInformation(StaffInformation staffInformation);

    default String getNativeLanguage(List<UserRoleEnum> roles) {
        if (roles == null || roles.stream().noneMatch(role -> role == UserRoleEnum.T_NATIVE)) {
            return null;
        }

        return "Vietnamese";
    }
}
