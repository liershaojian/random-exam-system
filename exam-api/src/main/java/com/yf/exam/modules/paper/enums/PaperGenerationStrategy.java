package com.yf.exam.modules.paper.enums;

/**
 * 组卷策略枚举
 * 
 * @author 改进版
 * @since 2025-11-12
 */
public enum PaperGenerationStrategy {
    
    /**
     * 完全随机：不考虑难度分布，完全随机抽题
     */
    RANDOM(1, "完全随机", "不考虑难度分布，完全随机抽题"),
    
    /**
     * 难度均衡：按照指定的难度分布比例组卷
     */
    DIFFICULTY_BALANCED(2, "难度均衡", "按照指定的难度分布比例组卷，确保试卷难度合理"),
    
    /**
     * 智能组卷：综合考虑难度、使用频率、正确率等因素
     */
    INTELLIGENT(3, "智能组卷", "综合考虑难度分布、题目使用频率、历史正确率等多个维度"),
    
    /**
     * 低频优先：优先选择使用次数较少的题目
     */
    LOW_FREQUENCY(4, "低频优先", "优先选择使用次数较少的题目，避免题目重复");
    
    private final Integer code;
    private final String name;
    private final String description;
    
    PaperGenerationStrategy(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据code获取策略
     */
    public static PaperGenerationStrategy getByCode(Integer code) {
        if (code == null) {
            return RANDOM;
        }
        for (PaperGenerationStrategy strategy : values()) {
            if (strategy.getCode().equals(code)) {
                return strategy;
            }
        }
        return RANDOM;
    }
}
