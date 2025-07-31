package org.wei.messagedistributionservice.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.channels")
    Page<Group> findAllWithChannels(Pageable pageable);
    
    Optional<Group> findByGroupKey(String groupKey);
    
    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.channels WHERE g.groupKey = ?1")
    Optional<Group> findByGroupKeyWithChannels(String groupKey);
    
    List<Group> findByGroupKeyIn(List<String> groupKeys);
}