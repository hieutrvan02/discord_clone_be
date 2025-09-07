package com.example.auth.service;

import com.example.auth.entity.Channel;
import com.example.auth.entity.Server;
import com.example.auth.repository.ChannelRepository;
import com.example.auth.repository.ServerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Channel Service sử dụng Generic CRUD Base
 * Ví dụ cho Channel Management System
 */
@Service
@RequiredArgsConstructor
public class ChannelCrudService extends BaseCrudServiceImpl<Channel, Long, ChannelRepository> {
    
    private final ServerRepository serverRepository;
    
    public ChannelCrudService(ChannelRepository repository, ServerRepository serverRepository) {
        super(repository);
        this.serverRepository = serverRepository;
    }
    
    // ========== BUSINESS LOGIC METHODS ==========
    
    /**
     * Tạo channel trong server
     */
    public Channel createChannelInServer(String name, String type, Long serverId) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));
        
        Channel channel = new Channel();
        channel.setName(name);
        channel.setType(type);
        channel.setServer(server);
        
        return create(channel);
    }
    
    /**
     * Lấy tất cả channels của server
     */
    public List<Channel> getChannelsByServer(Long serverId) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));
        
        return repository.findByServer(server);
    }
    
    /**
     * Lấy channels theo type
     */
    public List<Channel> getChannelsByType(String type) {
        return repository.findByType(type);
    }
    
    // ========== OVERRIDE HOOK METHODS ==========
    
    @Override
    protected void validateBeforeCreate(Channel entity) {
        // Kiểm tra tên channel không được trùng trong cùng server
        if (entity.getServer() != null) {
            boolean nameExists = repository.existsByNameAndServer(entity.getName(), entity.getServer());
            if (nameExists) {
                throw new RuntimeException("Channel name already exists in this server: " + entity.getName());
            }
        }
        
        // Kiểm tra type hợp lệ
        if (entity.getType() == null || (!entity.getType().equals("text") && !entity.getType().equals("voice"))) {
            throw new RuntimeException("Channel type must be 'text' or 'voice'");
        }
    }
    
    @Override
    protected void validateBeforeUpdate(Long id, Channel newEntity, Channel existingEntity) {
        // Kiểm tra tên channel không được trùng trong cùng server (trừ chính nó)
        if (newEntity.getServer() != null) {
            boolean nameExists = repository.existsByNameAndServerAndIdNot(
                    newEntity.getName(), 
                    newEntity.getServer(), 
                    id);
            if (nameExists) {
                throw new RuntimeException("Channel name already exists in this server: " + newEntity.getName());
            }
        }
        
        // Kiểm tra type hợp lệ
        if (newEntity.getType() != null && 
            !newEntity.getType().equals("text") && 
            !newEntity.getType().equals("voice")) {
            throw new RuntimeException("Channel type must be 'text' or 'voice'");
        }
    }
    
    @Override
    protected void validateBeforeDelete(Long id, Channel entity) {
        // Kiểm tra xem channel có messages không
        if (entity.getMessages() != null && !entity.getMessages().isEmpty()) {
            throw new RuntimeException("Cannot delete channel that contains messages");
        }
    }
    
    @Override
    protected void copyProperties(Channel source, Channel target) {
        target.setName(source.getName());
        target.setType(source.getType());
        target.setServer(source.getServer());
    }
    
    @Override
    protected String getEntityName() {
        return "Channel";
    }
}
