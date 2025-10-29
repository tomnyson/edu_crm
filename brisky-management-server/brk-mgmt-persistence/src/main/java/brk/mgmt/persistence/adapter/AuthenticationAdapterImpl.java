package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.enums.DepartmentEnum;
import brk.mgmt.common.intf.enums.UserRoleEnum;
import brk.mgmt.persistence.jpa.repository.StudentRepository;
import brk.mgmt.persistence.jpa.repository.TeacherRepository;
import brk.mgmt.persistence.jpa.repository.UserRepository;
import brk.mgmt.persistence.mapper.StudentMapper;
import brk.mgmt.persistence.mapper.TeacherMapper;
import brk.mgmt.persistence.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.security.authentication.AuthenticationAdapter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationAdapterImpl implements AuthenticationAdapter {
    UserRepository userRepository;
    UserMapper userMapper;

    TeacherRepository teacherRepository;
    TeacherMapper teacherMapper;

    StudentRepository studentRepository;
    StudentMapper studentMapper;

    @Override
    public Optional<?> findByEmailOrUsername(String emailOrUsername, List<?> authorities) {
        if (StringUtils.isNoneBlank(emailOrUsername)) {
            Set<DepartmentEnum> departments = this.castToDepartments(authorities);
            if (departments.isEmpty()) {
                return this.tryAllUserRepositoriesByEmailOrUsername(emailOrUsername);
            }

            if (departments.contains(DepartmentEnum.ALL) || departments.contains(DepartmentEnum.OFFICE)) {
                return userRepository.findByUsernameOrEmail(emailOrUsername, emailOrUsername).map(userMapper::toUserDTO);
            } else if (departments.contains(DepartmentEnum.ACADEMIC)) {
                return teacherRepository.findByUsernameOrEmail(emailOrUsername, emailOrUsername).map(teacherMapper::toTeacherDTO);
            } else if (departments.contains(DepartmentEnum.NONE)) {
                return studentRepository.findByUsernameOrEmail(emailOrUsername, emailOrUsername).map(studentMapper::toStudentDTO);
            }
        }

        return Optional.empty();
    }

    private Optional<?> tryAllUserRepositoriesByEmailOrUsername(String emailOrderUsername) {
        Optional<?> optUser = userRepository.findByUsernameOrEmail(emailOrderUsername, emailOrderUsername).map(userMapper::toUserDTO);
        if (optUser.isPresent()) {
            return optUser;
        }

        optUser = teacherRepository.findByUsernameOrEmail(emailOrderUsername, emailOrderUsername)
                .map(teacherMapper::toTeacherDTO);
        if (optUser.isPresent()) {
            return optUser;
        }

        return studentRepository.findByUsernameOrEmail(emailOrderUsername, emailOrderUsername).map(studentMapper::toStudentDTO);
    }

    @Override
    public Optional<?> findByUserMobile(String countryCode, String mobile, List<?> authorities) {
        if (StringUtils.isNoneBlank(countryCode) && StringUtils.isNoneBlank(mobile)) {
            Set<DepartmentEnum> departments = this.castToDepartments(authorities);
            if (departments.isEmpty()) {
                return this.tryAllUserRepositoriesByMobile(countryCode, mobile);
            }

            if (departments.contains(DepartmentEnum.ALL) || departments.contains(DepartmentEnum.OFFICE)) {
                return userRepository.findFirstByCountryCodeAndMobile(countryCode, mobile).map(userMapper::toUserDTO);
            } else if (departments.contains(DepartmentEnum.ACADEMIC)) {
                return teacherRepository.findFirstByCountryCodeAndMobile(countryCode, mobile).map(teacherMapper::toTeacherDTO);
            } else if (departments.contains(DepartmentEnum.NONE)) {
                return studentRepository.findFirstByCountryCodeAndMobile(countryCode, mobile).map(studentMapper::toStudentDTO);
            }
        }
        return Optional.empty();
    }

    private Optional<?> tryAllUserRepositoriesByMobile(String countryCode, String mobile) {
        Optional<?> optUser = userRepository.findFirstByCountryCodeAndMobile(countryCode, mobile).map(userMapper::toUserDTO);
        if (optUser.isPresent()) {
            return optUser;
        }

        optUser = teacherRepository.findFirstByCountryCodeAndMobile(countryCode, mobile)
                .map(teacherMapper::toTeacherDTO);
        if (optUser.isPresent()) {
            return optUser;
        }

        return studentRepository.findFirstByCountryCodeAndMobile(countryCode, mobile).map(studentMapper::toStudentDTO);
    }

    private Set<DepartmentEnum> castToDepartments(List<?> authorities) {
        if (authorities.isEmpty()) {
            return new HashSet<>();
        }

        Class<?> clazz = authorities.get(0).getClass();
        if (clazz.equals(UserRoleEnum.class)) {
            return new HashSet<>(((List<UserRoleEnum>) authorities).stream()
                    .map(UserRoleEnum::getDepartment)
                    .toList());
        } else if (clazz.equals(String.class)) {
            return new HashSet<>(((List<String>) authorities).stream()
                    .map(UserRoleEnum::of)
                    .filter(Objects::nonNull)
                    .map(UserRoleEnum::getDepartment)
                    .toList());
        } else if (clazz.equals(SimpleGrantedAuthority.class)) {
            return new HashSet<>(((List<SimpleGrantedAuthority>) authorities).stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(UserRoleEnum::of)
                    .filter(Objects::nonNull)
                    .map(UserRoleEnum::getDepartment)
                    .toList());
        }

        return new HashSet<>();
    }
}
