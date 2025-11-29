package com.yf.exam.modules.paper.service.impl;

import com.yf.exam.core.exception.ServiceException;
import com.yf.exam.modules.exam.dto.ExamRepoDTO;
import com.yf.exam.modules.exam.dto.ext.ExamRepoExtDTO;
import com.yf.exam.modules.paper.entity.PaperQu;
import com.yf.exam.modules.paper.enums.PaperGenerationStrategy;
import com.yf.exam.modules.paper.service.PaperGenerationService;
import com.yf.exam.modules.qu.entity.Qu;
import com.yf.exam.modules.qu.enums.QuType;
import com.yf.exam.modules.qu.service.QuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 改进的组卷算法服务实现
 * 
 * @author 改进版
 * @since 2025-11-12
 */
@Slf4j
@Service
public class PaperGenerationServiceImpl implements PaperGenerationService {

    @Autowired
    private QuService quService;

    @Override
    public List<PaperQu> generatePaper(List<ExamRepoExtDTO> examRepoList) {
        
        if (CollectionUtils.isEmpty(examRepoList)) {
            throw new ServiceException(1, "题库配置不能为空！");
        }

        // 验证题库是否满足要求
        if (!validatePaperRequirement(examRepoList)) {
            throw new ServiceException(1, "题库题目数量不足，无法满足组卷要求！");
        }

        // 最终的题目列表
        List<PaperQu> quList = new ArrayList<>();
        
        // 排除ID，避免题目重复
        List<String> excludes = new ArrayList<>();
        excludes.add("none");

        for (ExamRepoExtDTO repoConfig : examRepoList) {
            
            // 获取组卷策略，默认为随机
            PaperGenerationStrategy strategy = PaperGenerationStrategy.getByCode(
                repoConfig.getGenerationStrategy()
            );
            
            log.info("题库[{}]使用组卷策略：{}", repoConfig.getRepoId(), strategy.getName());

            // 根据策略生成各类型题目
            generateQuestionsByType(repoConfig, QuType.RADIO, strategy, excludes, quList);
            generateQuestionsByType(repoConfig, QuType.MULTI, strategy, excludes, quList);
            generateQuestionsByType(repoConfig, QuType.JUDGE, strategy, excludes, quList);
        }

        return quList;
    }

    /**
     * 根据题型和策略生成题目
     */
    private void generateQuestionsByType(ExamRepoExtDTO repoConfig, Integer quType, 
                                        PaperGenerationStrategy strategy,
                                        List<String> excludes, List<PaperQu> quList) {
        
        int count = getQuestionCountByType(repoConfig, quType);
        if (count <= 0) {
            return;
        }

        List<Qu> questions;
        
        switch (strategy) {
            case DIFFICULTY_BALANCED:
                // 难度均衡策略
                questions = generateByDifficultyBalanced(repoConfig, quType, count, excludes);
                break;
                
            case INTELLIGENT:
                // 智能组卷策略
                questions = generateByIntelligent(repoConfig, quType, count, excludes);
                break;
                
            case LOW_FREQUENCY:
                // 低频优先策略（使用智能算法实现）
                questions = generateByIntelligent(repoConfig, quType, count, excludes);
                break;
                
            case RANDOM:
            default:
                // 完全随机策略
                questions = quService.listByRandom(repoConfig.getRepoId(), quType, excludes, count);
                break;
        }

        // 将题目添加到试卷中
        for (Qu qu : questions) {
            PaperQu paperQu = processPaperQu(repoConfig, qu);
            quList.add(paperQu);
            excludes.add(qu.getId());
        }
    }

    /**
     * 难度均衡组卷：按难度比例分配题目
     */
    private List<Qu> generateByDifficultyBalanced(ExamRepoExtDTO repoConfig, Integer quType,
                                                  int totalCount, List<String> excludes) {
        
        List<Qu> result = new ArrayList<>();
        
        // 获取难度分布配置，默认：简单30%、中等50%、困难20%
        int easyRate = repoConfig.getDifficultyEasyRate() != null ? repoConfig.getDifficultyEasyRate() : 30;
        int mediumRate = repoConfig.getDifficultyMediumRate() != null ? repoConfig.getDifficultyMediumRate() : 50;
        int hardRate = repoConfig.getDifficultyHardRate() != null ? repoConfig.getDifficultyHardRate() : 20;
        
        // 计算各难度题目数量
        int easyCount = (int) Math.ceil(totalCount * easyRate / 100.0);
        int mediumCount = (int) Math.ceil(totalCount * mediumRate / 100.0);
        int hardCount = totalCount - easyCount - mediumCount; // 剩余的分配给困难题
        
        log.info("难度均衡组卷 - 简单题:{}, 中等题:{}, 困难题:{}", easyCount, mediumCount, hardCount);
        
        // 抽取简单题（难度1-2）
        if (easyCount > 0) {
            List<Qu> easyQuestions = quService.listByDifficultyRandom(
                repoConfig.getRepoId(), quType, 1, excludes, easyCount / 2
            );
            result.addAll(easyQuestions);
            easyQuestions.forEach(q -> excludes.add(q.getId()));
            
            if (easyCount > easyQuestions.size()) {
                List<Qu> fairlyEasy = quService.listByDifficultyRandom(
                    repoConfig.getRepoId(), quType, 2, excludes, easyCount - easyQuestions.size()
                );
                result.addAll(fairlyEasy);
                fairlyEasy.forEach(q -> excludes.add(q.getId()));
            }
        }
        
        // 抽取中等题（难度3）
        if (mediumCount > 0) {
            List<Qu> mediumQuestions = quService.listByDifficultyRandom(
                repoConfig.getRepoId(), quType, 3, excludes, mediumCount
            );
            result.addAll(mediumQuestions);
            mediumQuestions.forEach(q -> excludes.add(q.getId()));
        }
        
        // 抽取困难题（难度4-5）
        if (hardCount > 0) {
            List<Qu> hardQuestions = quService.listByDifficultyRandom(
                repoConfig.getRepoId(), quType, 4, excludes, hardCount / 2
            );
            result.addAll(hardQuestions);
            hardQuestions.forEach(q -> excludes.add(q.getId()));
            
            if (hardCount > hardQuestions.size()) {
                List<Qu> veryHard = quService.listByDifficultyRandom(
                    repoConfig.getRepoId(), quType, 5, excludes, hardCount - hardQuestions.size()
                );
                result.addAll(veryHard);
                veryHard.forEach(q -> excludes.add(q.getId()));
            }
        }
        
        // 如果难度题目不够，用随机题补足
        if (result.size() < totalCount) {
            int remainCount = totalCount - result.size();
            List<Qu> randomQuestions = quService.listByRandom(
                repoConfig.getRepoId(), quType, excludes, remainCount
            );
            result.addAll(randomQuestions);
        }
        
        return result;
    }

    /**
     * 智能组卷：综合考虑难度、使用频率、正确率
     */
    private List<Qu> generateByIntelligent(ExamRepoExtDTO repoConfig, Integer quType,
                                           int totalCount, List<String> excludes) {
        
        List<Qu> result = new ArrayList<>();
        
        // 获取难度分布配置
        int easyRate = repoConfig.getDifficultyEasyRate() != null ? repoConfig.getDifficultyEasyRate() : 30;
        int mediumRate = repoConfig.getDifficultyMediumRate() != null ? repoConfig.getDifficultyMediumRate() : 50;
        int hardRate = repoConfig.getDifficultyHardRate() != null ? repoConfig.getDifficultyHardRate() : 20;
        
        // 计算各难度题目数量
        int easyCount = (int) Math.ceil(totalCount * easyRate / 100.0);
        int mediumCount = (int) Math.ceil(totalCount * mediumRate / 100.0);
        int hardCount = totalCount - easyCount - mediumCount;
        
        log.info("智能组卷 - 简单题:{}, 中等题:{}, 困难题:{}", easyCount, mediumCount, hardCount);
        
        // 使用智能算法抽取各难度题目
        if (easyCount > 0) {
            List<Qu> easyQuestions = quService.listByIntelligentRandom(
                repoConfig.getRepoId(), quType, 1, excludes, easyCount / 2
            );
            result.addAll(easyQuestions);
            easyQuestions.forEach(q -> excludes.add(q.getId()));
            
            if (easyCount > easyQuestions.size()) {
                List<Qu> fairlyEasy = quService.listByIntelligentRandom(
                    repoConfig.getRepoId(), quType, 2, excludes, easyCount - easyQuestions.size()
                );
                result.addAll(fairlyEasy);
                fairlyEasy.forEach(q -> excludes.add(q.getId()));
            }
        }
        
        if (mediumCount > 0) {
            List<Qu> mediumQuestions = quService.listByIntelligentRandom(
                repoConfig.getRepoId(), quType, 3, excludes, mediumCount
            );
            result.addAll(mediumQuestions);
            mediumQuestions.forEach(q -> excludes.add(q.getId()));
        }
        
        if (hardCount > 0) {
            List<Qu> hardQuestions = quService.listByIntelligentRandom(
                repoConfig.getRepoId(), quType, 4, excludes, hardCount / 2
            );
            result.addAll(hardQuestions);
            hardQuestions.forEach(q -> excludes.add(q.getId()));
            
            if (hardCount > hardQuestions.size()) {
                List<Qu> veryHard = quService.listByIntelligentRandom(
                    repoConfig.getRepoId(), quType, 5, excludes, hardCount - hardQuestions.size()
                );
                result.addAll(veryHard);
                veryHard.forEach(q -> excludes.add(q.getId()));
            }
        }
        
        // 如果题目不够，用随机题补足
        if (result.size() < totalCount) {
            int remainCount = totalCount - result.size();
            List<Qu> randomQuestions = quService.listByRandom(
                repoConfig.getRepoId(), quType, excludes, remainCount
            );
            result.addAll(randomQuestions);
        }
        
        return result;
    }

    /**
     * 填充试题题目信息
     */
    private PaperQu processPaperQu(ExamRepoDTO repo, Qu qu) {
        PaperQu paperQu = new PaperQu();
        paperQu.setQuId(qu.getId());
        paperQu.setAnswered(false);
        paperQu.setIsRight(false);
        paperQu.setQuType(qu.getQuType());

        if (QuType.RADIO.equals(qu.getQuType())) {
            paperQu.setScore(repo.getRadioScore());
            paperQu.setActualScore(repo.getRadioScore());
        }

        if (QuType.MULTI.equals(qu.getQuType())) {
            paperQu.setScore(repo.getMultiScore());
            paperQu.setActualScore(repo.getMultiScore());
        }

        if (QuType.JUDGE.equals(qu.getQuType())) {
            paperQu.setScore(repo.getJudgeScore());
            paperQu.setActualScore(repo.getJudgeScore());
        }

        return paperQu;
    }

    /**
     * 获取指定题型的题目数量
     */
    private int getQuestionCountByType(ExamRepoExtDTO repoConfig, Integer quType) {
        if (QuType.RADIO.equals(quType)) {
            return repoConfig.getRadioCount() != null ? repoConfig.getRadioCount() : 0;
        } else if (QuType.MULTI.equals(quType)) {
            return repoConfig.getMultiCount() != null ? repoConfig.getMultiCount() : 0;
        } else if (QuType.JUDGE.equals(quType)) {
            return repoConfig.getJudgeCount() != null ? repoConfig.getJudgeCount() : 0;
        }
        return 0;
    }

    @Override
    public boolean validatePaperRequirement(List<ExamRepoExtDTO> examRepoList) {
        
        for (ExamRepoExtDTO repoConfig : examRepoList) {
            
            // 验证单选题
            if (repoConfig.getRadioCount() != null && repoConfig.getRadioCount() > 0) {
                Integer availableCount = quService.countByDifficulty(
                    repoConfig.getRepoId(), QuType.RADIO, null
                );
                if (availableCount == null || availableCount < repoConfig.getRadioCount()) {
                    log.warn("题库[{}]单选题数量不足，需要:{}, 可用:{}", 
                        repoConfig.getRepoId(), repoConfig.getRadioCount(), availableCount);
                    return false;
                }
            }
            
            // 验证多选题
            if (repoConfig.getMultiCount() != null && repoConfig.getMultiCount() > 0) {
                Integer availableCount = quService.countByDifficulty(
                    repoConfig.getRepoId(), QuType.MULTI, null
                );
                if (availableCount == null || availableCount < repoConfig.getMultiCount()) {
                    log.warn("题库[{}]多选题数量不足，需要:{}, 可用:{}", 
                        repoConfig.getRepoId(), repoConfig.getMultiCount(), availableCount);
                    return false;
                }
            }
            
            // 验证判断题
            if (repoConfig.getJudgeCount() != null && repoConfig.getJudgeCount() > 0) {
                Integer availableCount = quService.countByDifficulty(
                    repoConfig.getRepoId(), QuType.JUDGE, null
                );
                if (availableCount == null || availableCount < repoConfig.getJudgeCount()) {
                    log.warn("题库[{}]判断题数量不足，需要:{}, 可用:{}", 
                        repoConfig.getRepoId(), repoConfig.getJudgeCount(), availableCount);
                    return false;
                }
            }
        }
        
        return true;
    }
}
