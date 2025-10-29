package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.persistence.jpa.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

import java.util.List;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface UserMapper extends BaseUserMapper {
    @Mapping(target = "roles", expression = "java(toUserRoleList(user.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuids(user.getBranchUuids()))")
    UserDTO toUserDTO(User user);

    List<UserDTO> toUserDTOList(List<User> user);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserEntityRoles(staffInformation.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuidListString(staffInformation.getBranchUuids()))")
    User fromStaffInformation(StaffInformation staffInformation);

    @Mapping(target = "teacherScheduleColor", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserRoleList(user.getRoles()))")
    @Mapping(target = "departments", expression = "java(toDepartments(user.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuids(user.getBranchUuids()))")
    StaffInformation fromUser(User user);

    List<StaffInformation> fromUsers(List<User> user);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "roles", expression = "java(toUserEntityRoles(userDTO.getRoles()))")
    @Mapping(target = "branchUuids", expression = "java(toBranchUuidListString(userDTO.getBranchUuids()))")
    User toUserEntity(UserDTO userDTO);

    List<User> toUserEntityList(List<UserDTO> userDTOList);
}
