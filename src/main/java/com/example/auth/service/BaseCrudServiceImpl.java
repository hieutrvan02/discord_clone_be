package com.example.auth.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Abstract implementation của BaseCrudService
 * Cung cấp default implementation cho các CRUD operations cơ bản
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
        // Hook để validate trước khi tạo
        validateBeforeCreate(entity);
        
        T savedEntity = repository.save(entity);
        
        // Hook để xử lý sau khi tạo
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
        // Kiểm tra entity có tồn tại không
        T existingEntity = getById(id);
        
        // Hook để validate trước khi update
        validateBeforeUpdate(id, entity, existingEntity);
        
        // Copy data từ entity mới vào existing entity
        copyProperties(entity, existingEntity);
        
        T updatedEntity = repository.save(existingEntity);
        
        // Hook để xử lý sau khi update
        afterUpdate(updatedEntity);
        
        return updatedEntity;
    }
    
    @Override
    public void deleteById(ID id) {
        T entity = getById(id);
        
        // Hook để validate trước khi xóa
        validateBeforeDelete(id, entity);
        
        repository.deleteById(id);
        
        // Hook để xử lý sau khi xóa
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
     * Validate entity trước khi tạo
     * @param entity Entity cần validate
     */
    protected void validateBeforeCreate(T entity) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Validate entity trước khi update
     * @param id ID của entity
     * @param newEntity Entity mới
     * @param existingEntity Entity hiện tại
     */
    protected void validateBeforeUpdate(ID id, T newEntity, T existingEntity) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Validate entity trước khi xóa
     * @param id ID của entity
     * @param entity Entity cần xóa
     */
    protected void validateBeforeDelete(ID id, T entity) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Xử lý sau khi tạo entity
     * @param entity Entity đã được tạo
     */
    protected void afterCreate(T entity) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Xử lý sau khi update entity
     * @param entity Entity đã được update
     */
    protected void afterUpdate(T entity) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Xử lý sau khi xóa entity
     * @param id ID của entity đã bị xóa
     */
    protected void afterDelete(ID id) {
        // Default: không làm gì, override trong concrete class nếu cần
    }
    
    /**
     * Copy properties từ source entity sang target entity
     * @param source Source entity
     * @param target Target entity
     */
    protected abstract void copyProperties(T source, T target);
    
    /**
     * Lấy tên entity để hiển thị trong error messages
     * @return Tên entity
     */
    protected abstract String getEntityName();
}
