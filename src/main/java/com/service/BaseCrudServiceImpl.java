package com.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Abstract implementation cá»§a BaseCrudService
 * Cung cáº¥p default implementation cho cÃ¡c CRUD operations cÆ¡ báº£n
 * 
 * @param <T> Entity type
 * @param <ID> ID type
 * @param <R> Repository type
 */
public abstract class BaseCrudServiceImpl<T, ID, R extends JpaRepository<T, ID>> 
        implements BaseCrudService<T, ID> {
    
    protected final R repository;
    
    protected BaseCrudServiceImpl(R repository) {
        this.repository = repository;
    }
    
    @Override
    public T create(T entity) {
        // Hook Ä‘á»ƒ validate trÆ°á»›c khi táº¡o
        validateBeforeCreate(entity);
        
        T savedEntity = repository.save(entity);
        
        // Hook Ä‘á»ƒ xá»­ lÃ½ sau khi táº¡o
        afterCreate(savedEntity);
        
        return savedEntity;
    }
    
    @Override
    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }
    
    @Override
    public T getById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException(getEntityName() + " not found with id: " + id));
    }
    
    @Override
    public List<T> findAll() {
        return repository.findAll();
    }
    
    @Override
    public Page<T> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
    
    @Override
    public T update(ID id, T entity) {
        // Kiá»ƒm tra entity cÃ³ tá»“n táº¡i khÃ´ng
        T existingEntity = getById(id);
        
        // Hook Ä‘á»ƒ validate trÆ°á»›c khi update
        validateBeforeUpdate(id, entity, existingEntity);
        
        // Copy data tá»« entity má»›i vÃ o existing entity
        copyProperties(entity, existingEntity);
        
        T updatedEntity = repository.save(existingEntity);
        
        // Hook Ä‘á»ƒ xá»­ lÃ½ sau khi update
        afterUpdate(updatedEntity);
        
        return updatedEntity;
    }
    
    @Override
    public void deleteById(ID id) {
        T entity = getById(id);
        
        // Hook Ä‘á»ƒ validate trÆ°á»›c khi xÃ³a
        validateBeforeDelete(id, entity);
        
        repository.deleteById(id);
        
        // Hook Ä‘á»ƒ xá»­ lÃ½ sau khi xÃ³a
        afterDelete(id);
    }
    
    @Override
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }
    
    @Override
    public long count() {
        return repository.count();
    }
    
    // ========== HOOK METHODS - Override trong concrete classes ==========
    
    /**
     * Validate entity trÆ°á»›c khi táº¡o
     * @param entity Entity cáº§n validate
     */
    protected void validateBeforeCreate(T entity) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Validate entity trÆ°á»›c khi update
     * @param id ID cá»§a entity
     * @param newEntity Entity má»›i
     * @param existingEntity Entity hiá»‡n táº¡i
     */
    protected void validateBeforeUpdate(ID id, T newEntity, T existingEntity) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Validate entity trÆ°á»›c khi xÃ³a
     * @param id ID cá»§a entity
     * @param entity Entity cáº§n xÃ³a
     */
    protected void validateBeforeDelete(ID id, T entity) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Xá»­ lÃ½ sau khi táº¡o entity
     * @param entity Entity Ä‘Ã£ Ä‘Æ°á»£c táº¡o
     */
    protected void afterCreate(T entity) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Xá»­ lÃ½ sau khi update entity
     * @param entity Entity Ä‘Ã£ Ä‘Æ°á»£c update
     */
    protected void afterUpdate(T entity) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Xá»­ lÃ½ sau khi xÃ³a entity
     * @param id ID cá»§a entity Ä‘Ã£ bá»‹ xÃ³a
     */
    protected void afterDelete(ID id) {
        // Default: khÃ´ng lÃ m gÃ¬, override trong concrete class náº¿u cáº§n
    }
    
    /**
     * Copy properties tá»« source entity sang target entity
     * @param source Source entity
     * @param target Target entity
     */
    protected abstract void copyProperties(T source, T target);
    
    /**
     * Láº¥y tÃªn entity Ä‘á»ƒ hiá»ƒn thá»‹ trong error messages
     * @return TÃªn entity
     */
    protected abstract String getEntityName();
}

