package com.example.auth.controller;

import com.example.auth.annotation.HasPermission;
import com.example.auth.dto.MemberResponse;
import com.example.auth.dto.ServerRequest;
import com.example.auth.dto.ServerResponse;
import com.example.auth.dto.ServerUpdateRequest;
import com.example.auth.entity.Permission;
import com.example.auth.service.ServerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServerController {

    private final ServerService serverService;

    @PostMapping
    @HasPermission({Permission.SERVER_CREATE})
    public ResponseEntity<ServerResponse> createServer(@RequestBody ServerRequest request) {
        String userEmail = getCurrentUserEmail();
        ServerResponse response = serverService.createServer(request, userEmail);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{serverId}")
    @HasPermission({Permission.SERVER_UPDATE})
    public ResponseEntity<ServerResponse> updateServer(
            @PathVariable Long serverId,
            @RequestBody ServerUpdateRequest request) {
        String userEmail = getCurrentUserEmail();
        ServerResponse response = serverService.updateServer(serverId, request, userEmail);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{serverId}")
    @HasPermission({Permission.SERVER_DELETE})
    public ResponseEntity<Void> deleteServer(@PathVariable Long serverId) {
        String userEmail = getCurrentUserEmail();
        serverService.deleteServer(serverId, userEmail);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @HasPermission({Permission.SERVER_READ})
    public ResponseEntity<List<ServerResponse>> getAllServers() {
        List<ServerResponse> servers = serverService.getAllServers();
        return ResponseEntity.ok(servers);
    }

    @GetMapping("/public")
    public ResponseEntity<List<ServerResponse>> getPublicServers() {
        List<ServerResponse> servers = serverService.getPublicServers();
        return ResponseEntity.ok(servers);
    }

    @GetMapping("/{serverId}")
    @HasPermission({Permission.SERVER_READ})
    public ResponseEntity<ServerResponse> getServerById(@PathVariable Long serverId) {
        ServerResponse server = serverService.getServerById(serverId);
        return ResponseEntity.ok(server);
    }

    @GetMapping("/my-servers")
    @HasPermission({Permission.SERVER_READ})
    public ResponseEntity<List<ServerResponse>> getMyServers() {
        String userEmail = getCurrentUserEmail();
        List<ServerResponse> servers = serverService.getServersByUser(userEmail);
        return ResponseEntity.ok(servers);
    }

    @GetMapping("/{serverId}/members")
    @HasPermission({Permission.SERVER_READ})
    public ResponseEntity<List<MemberResponse>> getServerMembers(@PathVariable Long serverId) {
        List<MemberResponse> members = serverService.getServerMembers(serverId);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/{serverId}/members")
    @HasPermission({Permission.SERVER_MANAGE_MEMBERS})
    public ResponseEntity<ServerResponse> addMemberToServer(
            @PathVariable Long serverId,
            @RequestParam String userEmail,
            @RequestParam(defaultValue = "member") String role) {
        ServerResponse response = serverService.addMemberToServer(serverId, userEmail, role);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{serverId}/members/{userId}")
    @HasPermission({Permission.SERVER_MANAGE_MEMBERS})
    public ResponseEntity<ServerResponse> removeMemberFromServer(
            @PathVariable Long serverId,
            @PathVariable Long userId) {
        String currentUserEmail = getCurrentUserEmail();
        ServerResponse response = serverService.removeMemberFromServer(serverId, userId, currentUserEmail);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{serverId}/members/{userId}/role")
    @HasPermission({Permission.SERVER_MANAGE_MEMBERS})
    public ResponseEntity<ServerResponse> updateMemberRole(
            @PathVariable Long serverId,
            @PathVariable Long userId,
            @RequestParam String newRole) {
        String currentUserEmail = getCurrentUserEmail();
        ServerResponse response = serverService.updateMemberRole(serverId, userId, newRole, currentUserEmail);
        return ResponseEntity.ok(response);
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
} 