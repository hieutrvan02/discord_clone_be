package com.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD Service Interface Ä‘á»ƒ giáº£m boilerplate code
 * @param <T> Entity type
 * @param <ID> ID type
 */
public interface BaseCrudService<T, ID> {
    
    /**
     * Táº¡o entity má»›i
     * @param entity Entity cáº§n táº¡o
     * @return Entity Ä‘Ã£ Ä‘Æ°á»£c táº¡o
     */
    T create(T entity);
    
    /**
     * TÃ¬m entity theo ID
     * @param id ID cá»§a entity
     * @return Optional chá»©a entity hoáº·c empty
     */
    Optional<T> findById(ID id);
    
    /**
     * TÃ¬m entity theo ID, throw exception náº¿u khÃ´ng tÃ¬m tháº¥y
     * @param id ID cá»§a entity
     * @return Entity
     * @throws RuntimeException náº¿u khÃ´ng tÃ¬m tháº¥y
     */
    T getById(ID id);
    
    /**
     * Láº¥y táº¥t cáº£ entities
     * @return List táº¥t cáº£ entities
     */
    List<T> findAll();
    
    /**
     * Láº¥y entities vá»›i pagination
     * @param pageable Pagination parameters
     * @return Page chá»©a entities
     */
    Page<T> findAll(Pageable pageable);
    
    /**
     * Cáº­p nháº­t entity
     * @param id ID cá»§a entity cáº§n update
     * @param entity Entity vá»›i data má»›i
     * @return Entity Ä‘Ã£ Ä‘Æ°á»£c update
     */
    T update(ID id, T entity);
    
    /**
     * XÃ³a entity theo ID
     * @param id ID cá»§a entity cáº§n xÃ³a
     */
    void deleteById(ID id);
    
    /**
     * Kiá»ƒm tra entity cÃ³ tá»“n táº¡i khÃ´ng
     * @param id ID cá»§a entity
     * @return true náº¿u tá»“n táº¡i, false náº¿u khÃ´ng
     */
    boolean existsById(ID id);
    
    /**
     * Äáº¿m sá»‘ lÆ°á»£ng entities
     * @return Sá»‘ lÆ°á»£ng entities
     */
    long count();
}

