package com.healthydiet.repository;

import com.healthydiet.entity.AnalysisHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnalysisHistoryRepository extends JpaRepository<AnalysisHistory, Long> {
    
    /**
     * 查询指定用户的所有分析历史记录，按创建时间降序排列
     */
    List<AnalysisHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 查询指定用户最近N条分析历史记录
     */
    List<AnalysisHistory> findTop30ByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 查询指定用户在指定时间范围内的分析历史记录
     */
    List<AnalysisHistory> findByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(Long userId, LocalDateTime startDate, LocalDateTime endDate);
}
