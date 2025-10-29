package brk.mgmt.persistence.adapter;

import brk.mgmt.common.intf.adapter.TeacherAdapter;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.TeacherSearchCriteria;
import brk.mgmt.common.intf.model.admin.StaffInformation;
import brk.mgmt.common.util.CommonUtil;
import brk.mgmt.persistence.jpa.entity.Teacher;
import brk.mgmt.persistence.jpa.repository.JPACriteriaUtil;
import brk.mgmt.persistence.jpa.repository.TeacherRepository;
import brk.mgmt.persistence.mapper.TeacherMapper;
import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import omnibox.springframework.restinterface.constants.DefaultConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

import static omnibox.springframework.restinterface.constants.DefaultConstant.DEFAULT_PASSWORD;

@Log4j2
@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherAdapterImpl implements TeacherAdapter {
    TeacherRepository teacherRepository;
    TeacherMapper teacherMapper;

    @Override
    public BaseSearchResponse<TeacherDTO> findTeachersBy(TeacherSearchCriteria criteria) {
        Specification<Teacher> specs = Specification.where(TeacherRepository.withBranchUuid(criteria.getBranchUuid()))
                .and(TeacherRepository.withStatus(criteria.getStatus()))
                .and(TeacherRepository.withRole(criteria.getRole()))
                .and(TeacherRepository.withAny(criteria.getAny()));
        Page<Teacher> teachersPaging = teacherRepository.findAll(specs, JPACriteriaUtil.buildPageRequest(criteria));
        List<TeacherDTO> results =
                teacherMapper.toTeacherDTOList(teachersPaging.getContent());
        return BaseSearchResponse.<TeacherDTO>builder()
                .total(teachersPaging.getTotalElements())
                .currentPage(teachersPaging.getNumber())
                .results(results)
                .build();
    }

    @Override
    public UUID addNewTeacher(TeacherDTO teacherRequest) {
        validateTeacherCreationRequest(teacherRequest);

        Teacher newTeacher = teacherMapper.toTeacherEntity(teacherRequest);
        String mobileNumber = CommonUtil.trailingFirstZero(teacherRequest.getMobile());
        newTeacher.setMobile(mobileNumber == null ? "-" : mobileNumber);
        String password = teacherRequest.getPassword();
        newTeacher.setPassword(StringUtils.isBlank(password) ? DEFAULT_PASSWORD : password);
        newTeacher.setCountryCode(DefaultConstant.DEFAULT_COUNTRY_CODE);
        newTeacher.setCountry(DefaultConstant.DEFAULT_COUNTRY);
        newTeacher = teacherRepository.save(newTeacher);
        return newTeacher.getUuid();
    }

    @Override
    public TeacherDTO updateTeacher(UUID uuid, TeacherDTO teacherRequest) {
        Teacher teacher = teacherRepository.findById(uuid).orElse(null);
        if (teacher == null) {
            log.error("Cannot find teacher with UUID: {}", uuid);
            throw new NoResultException();
        }

        teacher = teacherMapper.toTeacherEntity(teacherRequest);
        teacher.setUuid(uuid);
        String mobileNumber = CommonUtil.trailingFirstZero(teacherRequest.getMobile());
        teacher.setMobile(mobileNumber == null ? "-" : mobileNumber);
        return teacherMapper.toTeacherDTO(teacherRepository.save(teacher));
    }

    @Override
    public List<StaffInformation> getAllTeachersByUuids(List<UUID> teacherUuids) {
        return teacherMapper.fromTeachers(teacherRepository.findAllByUuidIn(teacherUuids));
    }

    private void validateTeacherCreationRequest(TeacherDTO request) {
        if (request.getUsername() == null) {
            log.error("Username is required!");
            throw new IllegalArgumentException("serviceError.usernameRequired");
        }

        // teacher creation can only have 1 branchUuid in the request
        String branchUuidLikeValue = JPACriteriaUtil.toLikeValue(request.getBranchUuids().get(0).toString());
        if (teacherRepository.findFirstByBranchUuidsLikeAndUsername(branchUuidLikeValue, request.getUsername()) != null) {
            log.error("Teacher with id {} is already existed!", request.getUsername());
            throw new NonUniqueResultException("serviceError.teacherExisted");
        }
    }
}
