package com.example.auth.controller;

import com.example.auth.service.BaseCrudService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD Controller để giảm boilerplate code
 * Cung cấp các endpoints cơ bản cho CRUD operations
 * 
 * @param <T> Entity type
 * @param <ID> ID type
 */
public abstract class BaseCrudController<T, ID> {
    
    protected final BaseCrudService<T, ID> service;
    
    protected BaseCrudController(BaseCrudService<T, ID> service) {
        this.service = service;
    }
    
    /**
     * Tạo entity mới
     * POST /api/entities
     */
    @PostMapping
    public ResponseEntity<T> create(@RequestBody T entity) {
        T createdEntity = service.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEntity);
    }
    
    /**
     * Lấy entity theo ID
     * GET /api/entities/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<T> getById(@PathVariable ID id) {
        Optional<T> entity = service.findById(id);
        return entity.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Lấy tất cả entities
     * GET /api/entities
     */
    @GetMapping
    public ResponseEntity<List<T>> getAll() {
        List<T> entities = service.findAll();
        return ResponseEntity.ok(entities);
    }
    
    /**
     * Lấy entities với pagination
     * GET /api/entities/page?page=0&size=10&sort=id,asc
     */
    @GetMapping("/page")
    public ResponseEntity<Page<T>> getAllPaginated(Pageable pageable) {
        Page<T> entities = service.findAll(pageable);
        return ResponseEntity.ok(entities);
    }
    
    /**
     * Cập nhật entity
     * PUT /api/entities/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<T> update(@PathVariable ID id, @RequestBody T entity) {
        T updatedEntity = service.update(id, entity);
        return ResponseEntity.ok(updatedEntity);
    }
    
    /**
     * Xóa entity
     * DELETE /api/entities/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable ID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Kiểm tra entity có tồn tại không
     * HEAD /api/entities/{id}
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> exists(@PathVariable ID id) {
        boolean exists = service.existsById(id);
        return exists ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
    
    /**
     * Đếm số lượng entities
     * GET /api/entities/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        long count = service.count();
        return ResponseEntity.ok(count);
    }
}
