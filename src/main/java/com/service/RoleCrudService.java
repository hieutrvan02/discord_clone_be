package com.service;

import com.entity.Permission;
import com.entity.Role;
import com.entity.User;
import com.entity.UserRole;
import com.repository.RoleRepository;
import com.repository.UserRepository;
import com.repository.UserRoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Role Service sá»­ dá»¥ng Generic CRUD Base
 * Giáº£m boilerplate code vÃ  táº­p trung vÃ o business logic
 */
@Service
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
     * Táº¡o role vá»›i permissions
     */
    public Role createRoleWithPermissions(String name, String description, Set<Permission> permissions) {
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissions);
        
        return create(role);
    }
    
    /**
     * GÃ¡n role cho user
     */
    public void assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Role role = getById(roleId);
        
        // Kiá»ƒm tra xem user Ä‘Ã£ cÃ³ role nÃ y chÆ°a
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
     * Gá»¡ role khá»i user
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
     * Láº¥y permissions cá»§a user
     */
    public Set<Permission> getUserPermissions(Long userId) {
        List<UserRole> userRoles = userRoleRepository.findByUserId(userId);
        return userRoles.stream()
                .map(UserRole::getRole)
                .flatMap(role -> role.getPermissions().stream())
                .collect(Collectors.toSet());
    }
    
    /**
     * Láº¥y roles cá»§a user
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
        // Kiá»ƒm tra tÃªn role khÃ´ng Ä‘Æ°á»£c trÃ¹ng
        boolean nameExists = repository.existsByName(entity.getName());
        if (nameExists) {
            throw new RuntimeException("Role name already exists: " + entity.getName());
        }
        
        // Kiá»ƒm tra permissions khÃ´ng Ä‘Æ°á»£c null hoáº·c empty
        if (entity.getPermissions() == null || entity.getPermissions().isEmpty()) {
            throw new RuntimeException("Role must have at least one permission");
        }
    }
    
    @Override
    protected void validateBeforeUpdate(Long id, Role newEntity, Role existingEntity) {
        // Kiá»ƒm tra tÃªn role khÃ´ng Ä‘Æ°á»£c trÃ¹ng (trá»« chÃ­nh nÃ³)
        boolean nameExists = repository.existsByNameAndIdNot(newEntity.getName(), id);
        if (nameExists) {
            throw new RuntimeException("Role name already exists: " + newEntity.getName());
        }
        
        // Kiá»ƒm tra permissions khÃ´ng Ä‘Æ°á»£c null hoáº·c empty
        if (newEntity.getPermissions() == null || newEntity.getPermissions().isEmpty()) {
            throw new RuntimeException("Role must have at least one permission");
        }
    }
    
    @Override
    protected void validateBeforeDelete(Long id, Role entity) {
        // Kiá»ƒm tra xem cÃ³ user nÃ o Ä‘ang sá»­ dá»¥ng role nÃ y khÃ´ng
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

