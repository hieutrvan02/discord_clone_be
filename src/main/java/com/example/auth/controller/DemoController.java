package com.example.auth.controller;

import com.example.auth.annotation.HasPermission;
import com.example.auth.entity.Permission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/demo")
public class DemoController {

    @GetMapping("/public")
    public ResponseEntity<String> publicEndpoint() {
        return ResponseEntity.ok("Public endpoint - no authentication required!");
    }

    @GetMapping("/user")
    @HasPermission({Permission.USER_READ})
    public ResponseEntity<String> userEndpoint() {
        return ResponseEntity.ok("User endpoint - requires USER_READ permission!");
    }

    @GetMapping("/admin")
    @HasPermission({Permission.ADMIN_READ})
    public ResponseEntity<String> adminEndpoint() {
        return ResponseEntity.ok("Admin endpoint - requires ADMIN_READ permission!");
    }

    @GetMapping("/server-manager")
    @HasPermission({Permission.SERVER_READ, Permission.SERVER_MANAGE_MEMBERS})
    public ResponseEntity<String> serverManagerEndpoint() {
        return ResponseEntity.ok("Server manager endpoint - requires SERVER_READ OR SERVER_MANAGE_MEMBERS!");
    }

    @GetMapping("/super-admin")
    @HasPermission(value = {Permission.ADMIN_READ, Permission.SYSTEM_MANAGE}, requireAll = true)
    public ResponseEntity<String> superAdminEndpoint() {
        return ResponseEntity.ok("Super admin endpoint - requires BOTH ADMIN_READ AND SYSTEM_MANAGE!");
    }
}
