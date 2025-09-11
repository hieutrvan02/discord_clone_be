package com.service;

import com.entity.Channel;
import com.entity.Server;
import com.repository.ChannelRepository;
import com.repository.ServerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Channel Service sá»­ dá»¥ng Generic CRUD Base
 * VÃ­ dá»¥ cho Channel Management System
 */
@Service
public class ChannelCrudService extends BaseCrudServiceImpl<Channel, Long, ChannelRepository> {
    
    private final ServerRepository serverRepository;
    
    public ChannelCrudService(ChannelRepository repository, ServerRepository serverRepository) {
        super(repository);
        this.serverRepository = serverRepository;
    }
    
    // ========== BUSINESS LOGIC METHODS ==========
    
    /**
     * Táº¡o channel trong server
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
     * Láº¥y táº¥t cáº£ channels cá»§a server
     */
    public List<Channel> getChannelsByServer(Long serverId) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));
        
        return repository.findByServer(server);
    }
    
    /**
     * Láº¥y channels theo type
     */
    public List<Channel> getChannelsByType(String type) {
        return repository.findByType(type);
    }
    
    // ========== OVERRIDE HOOK METHODS ==========
    
    @Override
    protected void validateBeforeCreate(Channel entity) {
        // Kiá»ƒm tra tÃªn channel khÃ´ng Ä‘Æ°á»£c trÃ¹ng trong cÃ¹ng server
        if (entity.getServer() != null) {
            boolean nameExists = repository.existsByNameAndServer(entity.getName(), entity.getServer());
            if (nameExists) {
                throw new RuntimeException("Channel name already exists in this server: " + entity.getName());
            }
        }
        
        // Kiá»ƒm tra type há»£p lá»‡
        if (entity.getType() == null || (!entity.getType().equals("text") && !entity.getType().equals("voice"))) {
            throw new RuntimeException("Channel type must be 'text' or 'voice'");
        }
    }
    
    @Override
    protected void validateBeforeUpdate(Long id, Channel newEntity, Channel existingEntity) {
        // Kiá»ƒm tra tÃªn channel khÃ´ng Ä‘Æ°á»£c trÃ¹ng trong cÃ¹ng server (trá»« chÃ­nh nÃ³)
        if (newEntity.getServer() != null) {
            boolean nameExists = repository.existsByNameAndServerAndIdNot(
                    newEntity.getName(), 
                    newEntity.getServer(), 
                    id);
            if (nameExists) {
                throw new RuntimeException("Channel name already exists in this server: " + newEntity.getName());
            }
        }
        
        // Kiá»ƒm tra type há»£p lá»‡
        if (newEntity.getType() != null && 
            !newEntity.getType().equals("text") && 
            !newEntity.getType().equals("voice")) {
            throw new RuntimeException("Channel type must be 'text' or 'voice'");
        }
    }
    
    @Override
    protected void validateBeforeDelete(Long id, Channel entity) {
        // Kiá»ƒm tra xem channel cÃ³ messages khÃ´ng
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

