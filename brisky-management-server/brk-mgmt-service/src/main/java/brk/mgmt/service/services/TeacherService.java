package brk.mgmt.service.services;

import brk.mgmt.common.intf.adapter.TeacherAdapter;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.TeacherSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Log4j2
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherService {
    TeacherAdapter teacherAdapter;

    public BaseSearchResponse<TeacherDTO> findTeachersByCriteria(TeacherSearchCriteria criteria) {
        return teacherAdapter.findTeachersBy(criteria);
    }

    public UUID addNewTeacher(TeacherDTO request) {
        return teacherAdapter.addNewTeacher(request);
    }

    public TeacherDTO updateTeacher(UUID teacherUuid, TeacherDTO request) {
        return teacherAdapter.updateTeacher(teacherUuid, request);
    }
}
