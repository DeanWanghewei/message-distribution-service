package org.wei.messagedistributionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.wei.messagedistributionservice.dao.Message;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByStatusOrderByCreatedAtAsc(String status);
}