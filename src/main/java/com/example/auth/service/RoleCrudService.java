package com.example.auth.service;

import com.example.auth.entity.Permission;
import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.entity.UserRole;
import com.example.auth.repository.RoleRepository;
import com.example.auth.repository.UserRepository;
import com.example.auth.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Role Service sử dụng Generic CRUD Base
 * Giảm boilerplate code và tập trung vào business logic
 */
@Service
@RequiredArgsConstructor
public class RoleCrudService extends BaseCrudServiceImpl<Role, Long, RoleRepository> {
    
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    
    public RoleCrudService(RoleRepository repository, 
                          UserRepository userRepository, 
                          UserRoleRepository userRoleRepository) {
        super(repository);
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }
    
    // ========== BUSINESS LOGIC METHODS ==========
    
    /**
     * Tạo role với permissions
     */
    public Role createRoleWithPermissions(String name, String description, Set<Permission> permissions) {
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissions);
        
        return create(role);
    }
    
    /**
     * Gán role cho user
     */
    public void assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Role role = getById(roleId);
        
        // Kiểm tra xem user đã có role này chưa
        boolean alreadyHasRole = userRoleRepository.existsByUserAndRole(user, role);
        if (alreadyHasRole) {
            throw new RuntimeException("User already has this role");
        }
        
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.save(userRole);
    }
    
    /**
     * Gỡ role khỏi user
     */
    public void removeRoleFromUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Role role = getById(roleId);
        
        UserRole userRole = userRoleRepository.findByUserAndRole(user, role)
                .orElseThrow(() -> new RuntimeException("User does not have this role"));
        
        userRoleRepository.delete(userRole);
    }
    
    /**
     * Lấy permissions của user
     */
    public Set<Permission> getUserPermissions(Long userId) {
        List<UserRole> userRoles = userRoleRepository.findByUserId(userId);
        return userRoles.stream()
                .map(UserRole::getRole)
                .flatMap(role -> role.getPermissions().stream())
                .collect(Collectors.toSet());
    }
    
    /**
     * Lấy roles của user
     */
    public List<Role> getUserRoles(Long userId) {
        List<UserRole> userRoles = userRoleRepository.findByUserId(userId);
        return userRoles.stream()
                .map(UserRole::getRole)
                .collect(Collectors.toList());
    }
    
    // ========== OVERRIDE HOOK METHODS ==========
    
    @Override
    protected void validateBeforeCreate(Role entity) {
        // Kiểm tra tên role không được trùng
        boolean nameExists = repository.existsByName(entity.getName());
        if (nameExists) {
            throw new RuntimeException("Role name already exists: " + entity.getName());
        }
        
        // Kiểm tra permissions không được null hoặc empty
        if (entity.getPermissions() == null || entity.getPermissions().isEmpty()) {
            throw new RuntimeException("Role must have at least one permission");
        }
    }
    
    @Override
    protected void validateBeforeUpdate(Long id, Role newEntity, Role existingEntity) {
        // Kiểm tra tên role không được trùng (trừ chính nó)
        boolean nameExists = repository.existsByNameAndIdNot(newEntity.getName(), id);
        if (nameExists) {
            throw new RuntimeException("Role name already exists: " + newEntity.getName());
        }
        
        // Kiểm tra permissions không được null hoặc empty
        if (newEntity.getPermissions() == null || newEntity.getPermissions().isEmpty()) {
            throw new RuntimeException("Role must have at least one permission");
        }
    }
    
    @Override
    protected void validateBeforeDelete(Long id, Role entity) {
        // Kiểm tra xem có user nào đang sử dụng role này không
        boolean hasUsers = userRoleRepository.existsByRole(entity);
        if (hasUsers) {
            throw new RuntimeException("Cannot delete role that is assigned to users");
        }
    }
    
    @Override
    protected void copyProperties(Role source, Role target) {
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        target.setPermissions(source.getPermissions());
    }
    
    @Override
    protected String getEntityName() {
        return "Role";
    }
}
