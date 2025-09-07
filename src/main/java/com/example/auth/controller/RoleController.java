package com.example.auth.controller;

import com.example.auth.annotation.HasPermission;
import com.example.auth.entity.Permission;
import com.example.auth.entity.Role;
import com.example.auth.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PostMapping
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<Role> createRole(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Set<Permission> permissions) {
        Role role = roleService.createRole(name, description, permissions);
        return ResponseEntity.ok(role);
    }

    @PutMapping("/{roleId}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<Role> updateRole(
            @PathVariable Long roleId,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Set<Permission> permissions) {
        Role role = roleService.updateRole(roleId, name, description, permissions);
        return ResponseEntity.ok(role);
    }

    @DeleteMapping("/{roleId}")
    @HasPermission({Permission.ADMIN_DELETE})
    public ResponseEntity<Void> deleteRole(@PathVariable Long roleId) {
        roleService.deleteRole(roleId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{roleId}/users/{userId}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<Void> assignRoleToUser(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        roleService.assignRoleToUser(userId, roleId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{roleId}/users/{userId}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<Void> removeRoleFromUser(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        roleService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users/{userId}")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<List<Role>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(roleService.getUserRoles(userId));
    }

    @GetMapping("/users/{userId}/permissions")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<Set<Permission>> getUserPermissions(@PathVariable Long userId) {
        return ResponseEntity.ok(roleService.getUserPermissions(userId));
    }

    @GetMapping("/permissions")
    public ResponseEntity<Permission[]> getAllPermissions() {
        return ResponseEntity.ok(Permission.values());
    }
} 