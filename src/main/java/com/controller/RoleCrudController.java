package com.controller;

import com.annotation.HasPermission;
import com.entity.Permission;
import com.entity.Role;
import com.service.RoleCrudService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * Role Controller sá»­ dá»¥ng Generic CRUD Base
 * Tá»± Ä‘á»™ng cÃ³ cÃ¡c endpoints cÆ¡ báº£n + custom business endpoints
 */
@RestController
@RequestMapping("/api/v1/roles-crud")
public class RoleCrudController extends BaseCrudController<Role, Long> {
    
    private final RoleCrudService roleCrudService;
    
    public RoleCrudController(RoleCrudService roleCrudService) {
        super(roleCrudService);
        this.roleCrudService = roleCrudService;
    }
    
    // ========== CUSTOM BUSINESS ENDPOINTS ==========
    
    /**
     * Táº¡o role vá»›i permissions
     * POST /api/v1/roles-crud/with-permissions
     */
    @PostMapping("/with-permissions")
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<Role> createRoleWithPermissions(
            @RequestParam String name,
            @RequestParam String description,
            @RequestBody Set<Permission> permissions) {
        
        Role role = roleCrudService.createRoleWithPermissions(name, description, permissions);
        return ResponseEntity.ok(role);
    }
    
    /**
     * GÃ¡n role cho user
     * POST /api/v1/roles-crud/{roleId}/users/{userId}
     */
    @PostMapping("/{roleId}/users/{userId}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<String> assignRoleToUser(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        
        roleCrudService.assignRoleToUser(userId, roleId);
        return ResponseEntity.ok("Role assigned successfully");
    }
    
    /**
     * Gá»¡ role khá»i user
     * DELETE /api/v1/roles-crud/{roleId}/users/{userId}
     */
    @DeleteMapping("/{roleId}/users/{userId}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<String> removeRoleFromUser(
            @PathVariable Long roleId,
            @PathVariable Long userId) {
        
        roleCrudService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.ok("Role removed successfully");
    }
    
    /**
     * Láº¥y permissions cá»§a user
     * GET /api/v1/roles-crud/users/{userId}/permissions
     */
    @GetMapping("/users/{userId}/permissions")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<Set<Permission>> getUserPermissions(@PathVariable Long userId) {
        Set<Permission> permissions = roleCrudService.getUserPermissions(userId);
        return ResponseEntity.ok(permissions);
    }
    
    /**
     * Láº¥y roles cá»§a user
     * GET /api/v1/roles-crud/users/{userId}/roles
     */
    @GetMapping("/users/{userId}/roles")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<List<Role>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = roleCrudService.getUserRoles(userId);
        return ResponseEntity.ok(roles);
    }
    
    // ========== OVERRIDE BASE ENDPOINTS WITH PERMISSIONS ==========
    
    @Override
    @PostMapping
    @HasPermission({Permission.ADMIN_CREATE})
    public ResponseEntity<Role> create(@RequestBody Role entity) {
        return super.create(entity);
    }
    
    @Override
    @GetMapping("/{id}")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<Role> getById(@PathVariable Long id) {
        return super.getById(id);
    }
    
    @Override
    @GetMapping
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<List<Role>> getAll() {
        return super.getAll();
    }
    
    @Override
    @PutMapping("/{id}")
    @HasPermission({Permission.ADMIN_UPDATE})
    public ResponseEntity<Role> update(@PathVariable Long id, @RequestBody Role entity) {
        return super.update(id, entity);
    }
    
    @Override
    @DeleteMapping("/{id}")
    @HasPermission({Permission.ADMIN_DELETE})
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return super.delete(id);
    }
}

