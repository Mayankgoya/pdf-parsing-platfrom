package com.project.repository;

import com.project.model.ProcessingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcessingHistoryRepository extends JpaRepository<ProcessingHistory, Long> {
    List<ProcessingHistory> findByFileId(Long fileId);
}
