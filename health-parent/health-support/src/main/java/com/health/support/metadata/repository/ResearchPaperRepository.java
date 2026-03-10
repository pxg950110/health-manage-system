package com.health.support.metadata.repository;

import com.health.support.metadata.entity.ResearchPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 科研论文 Repository
 */
@Repository
public interface ResearchPaperRepository extends JpaRepository<ResearchPaper, Long> {

    /**
     * 根据专病ID查找论文
     */
    List<ResearchPaper> findByDiseaseId(Long diseaseId);

    /**
     * 根据状态查找论文
     */
    List<ResearchPaper> findByStatus(String status);

    /**
     * 根据论文类型查找论文
     */
    List<ResearchPaper> findByPaperType(String paperType);

    /**
     * 根据标题模糊查询
     */
    List<ResearchPaper> findByPaperTitleContaining(String keyword);

    /**
     * 查找AI生成的论文
     */
    List<ResearchPaper> findByAiGeneratedTrue();

    /**
     * 根据专病ID和状态查找论文
     */
    List<ResearchPaper> findByDiseaseIdAndStatus(Long diseaseId, String status);
}
