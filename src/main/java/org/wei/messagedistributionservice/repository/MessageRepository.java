package org.wei.messagedistributionservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.wei.messagedistributionservice.dao.Message;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByStatusOrderByCreatedAtAsc(String status);
    
    Page<Message> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Message> findByGroupKeyOrderByCreatedAtDesc(String groupKey, Pageable pageable);
    
    @Query("SELECT DISTINCT m.groupKey FROM Message m")
    List<String> findDistinctGroupKeys();
    
    @Query("SELECT m FROM Message m JOIN Group g ON m.groupKey = g.groupKey ORDER BY m.createdAt DESC")
    Page<Message> findAllWithGroupNameOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT m FROM Message m JOIN Group g ON m.groupKey = g.groupKey WHERE m.groupKey = ?1 ORDER BY m.createdAt DESC")
    Page<Message> findByGroupKeyWithGroupNameOrderByCreatedAtDesc(String groupKey, Pageable pageable);
}