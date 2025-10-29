package brk.mgmt.common.intf.adapter;

import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.TeacherSearchCriteria;
import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.model.admin.StaffInformation;

import java.util.List;
import java.util.UUID;

public interface TeacherAdapter {

    BaseSearchResponse<TeacherDTO> findTeachersBy(TeacherSearchCriteria criteria);

    UUID addNewTeacher(TeacherDTO teacherDTO);

    TeacherDTO updateTeacher(UUID uuid, TeacherDTO teacherRequest);

    List<StaffInformation> getAllTeachersByUuids(List<UUID> teacherUuids);
}
