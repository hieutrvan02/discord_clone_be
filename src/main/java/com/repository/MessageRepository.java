package com.repository;

import com.entity.Message;
import com.entity.Channel;
import com.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    // Lấy messages của channel với pagination
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    Page<Message> findByChannelOrderByCreatedAtDesc(@Param("channel") Channel channel, Pageable pageable);
    
    // Lấy messages của channel (không phân trang)
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.deletedAt IS NULL ORDER BY m.createdAt ASC")
    List<Message> findByChannelOrderByCreatedAtAsc(@Param("channel") Channel channel);
    
    // Lấy messages gần đây của channel
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<Message> findRecentMessagesByChannel(@Param("channel") Channel channel, Pageable pageable);
    
    // Tìm kiếm messages trong channel
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.content LIKE %:keyword% AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<Message> searchMessagesInChannel(@Param("channel") Channel channel, @Param("keyword") String keyword);
    
    // Lấy messages được pin trong channel
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.isPinned = true AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<Message> findPinnedMessagesByChannel(@Param("channel") Channel channel);
    
    // Đếm số messages của user trong channel
    @Query("SELECT COUNT(m) FROM Message m WHERE m.channel = :channel AND m.sender = :sender AND m.deletedAt IS NULL")
    Long countMessagesByUserInChannel(@Param("channel") Channel channel, @Param("sender") User sender);
    
    // Lấy messages của user
    @Query("SELECT m FROM Message m WHERE m.sender = :sender AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<Message> findBySenderOrderByCreatedAtDesc(@Param("sender") User sender, Pageable pageable);
    
    // Lấy messages được reply
    @Query("SELECT m FROM Message m WHERE m.replyToMessage = :replyToMessage AND m.deletedAt IS NULL ORDER BY m.createdAt ASC")
    List<Message> findRepliesToMessage(@Param("replyToMessage") Message replyToMessage);
    
    // Lấy messages trong khoảng thời gian
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.createdAt BETWEEN :startTime AND :endTime AND m.deletedAt IS NULL ORDER BY m.createdAt ASC")
    List<Message> findMessagesInTimeRange(@Param("channel") Channel channel, 
                                        @Param("startTime") LocalDateTime startTime, 
                                        @Param("endTime") LocalDateTime endTime);
    
    // Soft delete message
    @Query("UPDATE Message m SET m.deletedAt = :deletedAt WHERE m.id = :messageId")
    void softDeleteMessage(@Param("messageId") Long messageId, @Param("deletedAt") LocalDateTime deletedAt);
    
    // Kiểm tra message có tồn tại và không bị xóa
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM Message m WHERE m.id = :messageId AND m.deletedAt IS NULL")
    boolean existsByIdAndNotDeleted(@Param("messageId") Long messageId);
    
    // Lấy message cuối cùng của channel
    @Query("SELECT m FROM Message m WHERE m.channel = :channel AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    Optional<Message> findLastMessageByChannel(@Param("channel") Channel channel);
}