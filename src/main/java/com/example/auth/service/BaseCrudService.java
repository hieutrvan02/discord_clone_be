package com.example.auth.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD Service Interface để giảm boilerplate code
 * @param <T> Entity type
 * @param <ID> ID type
 */
public interface BaseCrudService<T, ID> {
    
    /**
     * Tạo entity mới
     * @param entity Entity cần tạo
     * @return Entity đã được tạo
     */
    T create(T entity);
    
    /**
     * Tìm entity theo ID
     * @param id ID của entity
     * @return Optional chứa entity hoặc empty
     */
    Optional<T> findById(ID id);
    
    /**
     * Tìm entity theo ID, throw exception nếu không tìm thấy
     * @param id ID của entity
     * @return Entity
     * @throws RuntimeException nếu không tìm thấy
     */
    T getById(ID id);
    
    /**
     * Lấy tất cả entities
     * @return List tất cả entities
     */
    List<T> findAll();
    
    /**
     * Lấy entities với pagination
     * @param pageable Pagination parameters
     * @return Page chứa entities
     */
    Page<T> findAll(Pageable pageable);
    
    /**
     * Cập nhật entity
     * @param id ID của entity cần update
     * @param entity Entity với data mới
     * @return Entity đã được update
     */
    T update(ID id, T entity);
    
    /**
     * Xóa entity theo ID
     * @param id ID của entity cần xóa
     */
    void deleteById(ID id);
    
    /**
     * Kiểm tra entity có tồn tại không
     * @param id ID của entity
     * @return true nếu tồn tại, false nếu không
     */
    boolean existsById(ID id);
    
    /**
     * Đếm số lượng entities
     * @return Số lượng entities
     */
    long count();
}
