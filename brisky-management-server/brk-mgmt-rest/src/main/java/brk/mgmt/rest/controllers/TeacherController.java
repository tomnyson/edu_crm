package brk.mgmt.rest.controllers;

import brk.mgmt.common.intf.dto.TeacherDTO;
import brk.mgmt.common.intf.model.BaseSearchResponse;
import brk.mgmt.common.intf.model.TeacherSearchCriteria;
import brk.mgmt.service.services.TeacherService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/teachers")
@AllArgsConstructor
@RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE, PrincipalRole.NATIVE_TEACHER,
        PrincipalRole.FOREIGN_TEACHER, PrincipalRole.TEACHING_ASSISTANT})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherController {
    TeacherService teacherService;

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public BaseSearchResponse<TeacherDTO> findTeachersByCriteria(@NotNull TeacherSearchCriteria criteria) {
        return teacherService.findTeachersByCriteria(criteria);
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public UUID addNewTeacher(@NotNull @RequestBody TeacherDTO teacherRequest) {
        return teacherService.addNewTeacher(teacherRequest);
    }

    @PutMapping("/{teacherUUid}")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR})
    public TeacherDTO updateTeacher(@PathVariable("teacherUUid") UUID teacherUuid, @NotNull @RequestBody TeacherDTO teacherRequest) {
        return teacherService.updateTeacher(teacherUuid, teacherRequest);
    }
}
