package com.sylvester.auth_implementation.controller;

import com.sylvester.auth_implementation.dto.RequestWithJustEmail;
import com.sylvester.auth_implementation.entity.Role;
import com.sylvester.auth_implementation.service.AuthService;
import com.sylvester.auth_implementation.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class controller {

    private final AuthService authService;
    private final RoleService roleService;



    @Operation(
            summary = "Add ADMIN role REST API",
            description = "Add a new role call 'ADMIN' to an existing user in the database"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/user/update/admin-role")
    public ResponseEntity<?> updateToAdmin(@RequestBody RequestWithJustEmail request) {
        authService.updateRoleTOAdmin(request);
        return ResponseEntity.ok("Admin Role Added");
    }

    @Operation(
            summary = "Add MANAGER role REST API",
            description = "Add a new role call 'MANAGER' to an existing user in the database"
    )
    @PostMapping("/users/update/user-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateToUser(@RequestBody RequestWithJustEmail request) {
        authService.updateRoleToManager(request);
        return ResponseEntity.ok("Added a new Role");
    }


    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUsers(@RequestParam String email) {

        return ResponseEntity.ok(authService.userEmail(email));

    }

    @PostMapping("/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRole(@RequestBody Role role) {
        roleService.createRole(role);
        return ResponseEntity.ok("Role created");
    }
}
