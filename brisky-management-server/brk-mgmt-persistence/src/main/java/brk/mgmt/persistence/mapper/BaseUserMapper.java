package brk.mgmt.persistence.mapper;

import brk.mgmt.common.intf.enums.DepartmentEnum;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface BaseUserMapper {
    default List<UserRoleEnum> toUserRoleList(String roles) {
        if (StringUtils.isBlank(roles)) {
            return new ArrayList<>();
        }
        return Stream.of(roles.replaceAll("\\[", "").replaceAll("]", "").split(","))
                .map(String::trim)
                .map(UserRoleEnum::of)
                .toList();
    }

    default List<DepartmentEnum> toDepartments(String roles) {
        if (StringUtils.isBlank(roles)) {
            return new ArrayList<>();
        }
        return Stream.of(roles.replaceAll("\\[", "").replaceAll("]", "").split(","))
                .map(String::trim)
                .map(UserRoleEnum::of)
                .filter(Objects::nonNull)
                .map(UserRoleEnum::getDepartment)
                .distinct()
                .toList();
    }

    default String toUserEntityRoles(List<UserRoleEnum> roles) {
        if (roles == null) {
            return "";
        }
        return roles.stream().map(UserRoleEnum::name).collect(Collectors.joining(","));
    }

    default List<UUID> toBranchUuids(String uuids) {
        if (StringUtils.isBlank(uuids)) {
            return new ArrayList<>();
        }
        return Stream.of(uuids.replaceAll("\\[", "").replaceAll("]", "").split(","))
                .map(String::trim)
                .map(UUID::fromString)
                .toList();
    }

    default String toBranchUuidListString(List<UUID> branchUuids) {
        if (branchUuids == null) {
            return "";
        }
        return branchUuids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }
}
