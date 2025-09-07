package com.example.auth.controller;

import com.example.auth.annotation.HasPermission;
import com.example.auth.entity.Channel;
import com.example.auth.entity.Permission;
import com.example.auth.service.ChannelCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Channel Controller sử dụng Generic CRUD Base
 * Ví dụ cho Channel Management System
 */
@RestController
@RequestMapping("/api/v1/channels-crud")
@RequiredArgsConstructor
public class ChannelCrudController extends BaseCrudController<Channel, Long> {
    
    private final ChannelCrudService channelCrudService;
    
    public ChannelCrudController(ChannelCrudService channelCrudService) {
        super(channelCrudService);
        this.channelCrudService = channelCrudService;
    }
    
    // ========== CUSTOM BUSINESS ENDPOINTS ==========
    
    /**
     * Tạo channel trong server
     * POST /api/v1/channels-crud/in-server
     */
    @PostMapping("/in-server")
    @HasPermission({Permission.CHANNEL_CREATE})
    public ResponseEntity<Channel> createChannelInServer(
            @RequestParam String name,
            @RequestParam String type,
            @RequestParam Long serverId) {
        
        Channel channel = channelCrudService.createChannelInServer(name, type, serverId);
        return ResponseEntity.ok(channel);
    }
    
    /**
     * Lấy channels của server
     * GET /api/v1/channels-crud/server/{serverId}
     */
    @GetMapping("/server/{serverId}")
    @HasPermission({Permission.CHANNEL_READ})
    public ResponseEntity<List<Channel>> getChannelsByServer(@PathVariable Long serverId) {
        List<Channel> channels = channelCrudService.getChannelsByServer(serverId);
        return ResponseEntity.ok(channels);
    }
    
    /**
     * Lấy channels theo type
     * GET /api/v1/channels-crud/type/{type}
     */
    @GetMapping("/type/{type}")
    @HasPermission({Permission.CHANNEL_READ})
    public ResponseEntity<List<Channel>> getChannelsByType(@PathVariable String type) {
        List<Channel> channels = channelCrudService.getChannelsByType(type);
        return ResponseEntity.ok(channels);
    }
    
    // ========== OVERRIDE BASE ENDPOINTS WITH PERMISSIONS ==========
    
    @Override
    @PostMapping
    @HasPermission({Permission.CHANNEL_CREATE})
    public ResponseEntity<Channel> create(@RequestBody Channel entity) {
        return super.create(entity);
    }
    
    @Override
    @GetMapping("/{id}")
    @HasPermission({Permission.CHANNEL_READ})
    public ResponseEntity<Channel> getById(@PathVariable Long id) {
        return super.getById(id);
    }
    
    @Override
    @GetMapping
    @HasPermission({Permission.CHANNEL_READ})
    public ResponseEntity<List<Channel>> getAll() {
        return super.getAll();
    }
    
    @Override
    @PutMapping("/{id}")
    @HasPermission({Permission.CHANNEL_UPDATE})
    public ResponseEntity<Channel> update(@PathVariable Long id, @RequestBody Channel entity) {
        return super.update(id, entity);
    }
    
    @Override
    @DeleteMapping("/{id}")
    @HasPermission({Permission.CHANNEL_DELETE})
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return super.delete(id);
    }
}
