package brk.mgmt.rest.controllers;

import brk.mgmt.common.intf.dto.BaseUserDTO;
import brk.mgmt.common.intf.dto.UserDTO;
import brk.mgmt.service.services.identity.UserService;
import jakarta.annotation.security.RolesAllowed;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import omnibox.springframework.restinterface.constants.PrincipalRole;
import omnibox.springframework.security.AppSecurityContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/user")
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @GetMapping("/profile")
    public <T extends BaseUserDTO> T getUserProfile() {
        Authentication authentication = AppSecurityContext.getAuthentication();
        return userService.getProfileFor(authentication);
    }

    @GetMapping("/parents")
    @ResponseStatus(code = HttpStatus.OK)
    @RolesAllowed({PrincipalRole.ADMINISTRATOR, PrincipalRole.CUSTOMER_SERVICE, PrincipalRole.FINANCE})
    public List<UserDTO> getAllParents(@RequestParam(required = false) UUID branchUuid) {
        return userService.getAllParents(branchUuid);
    }
}
