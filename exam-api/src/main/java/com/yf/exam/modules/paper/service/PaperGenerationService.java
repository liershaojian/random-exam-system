package com.yf.exam.modules.paper.service;

import com.yf.exam.modules.exam.dto.ext.ExamRepoExtDTO;
import com.yf.exam.modules.paper.entity.PaperQu;

import java.util.List;

/**
 * 组卷算法服务接口
 * 
 * @author 改进版
 * @since 2025-11-12
 */
public interface PaperGenerationService {
    
    /**
     * 根据题库配置生成试卷题目
     * @param examRepoList 考试题库配置列表
     * @return 试卷题目列表
     */
    List<PaperQu> generatePaper(List<ExamRepoExtDTO> examRepoList);
    
    /**
     * 验证题库是否满足组卷要求
     * @param examRepoList 考试题库配置列表
     * @return 验证结果，true-满足，false-不满足
     */
    boolean validatePaperRequirement(List<ExamRepoExtDTO> examRepoList);
}
