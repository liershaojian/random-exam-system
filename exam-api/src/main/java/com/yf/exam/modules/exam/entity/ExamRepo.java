package com.yf.exam.modules.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

/**
* <p>
* 考试题库实体类
* </p>
*
* @author 聪明笨狗
* @since 2020-09-05 11:14
*/
@Data
@TableName("el_exam_repo")
public class ExamRepo extends Model<ExamRepo> {

    private static final long serialVersionUID = 1L;
    
    /**
    * ID
    */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;
    
    /**
    * 考试ID
    */
    @TableField("exam_id")
    private String examId;
    
    /**
    * 题库ID
    */
    @TableField("repo_id")
    private String repoId;
    
    /**
    * 单选题数量
    */
    @TableField("radio_count")
    private Integer radioCount;
    
    /**
    * 单选题分数
    */
    @TableField("radio_score")
    private Integer radioScore;
    
    /**
    * 多选题数量
    */
    @TableField("multi_count")
    private Integer multiCount;
    
    /**
    * 多选题分数
    */
    @TableField("multi_score")
    private Integer multiScore;
    
    /**
    * 判断题数量
    */
    @TableField("judge_count")
    private Integer judgeCount;
    
    /**
    * 判断题分数
    */
    @TableField("judge_score")
    private Integer judgeScore;
    
    /**
     * 组卷策略：1-完全随机 2-难度均衡 3-智能组卷 4-低频优先
     */
    @TableField("generation_strategy")
    private Integer generationStrategy;
    
    /**
     * 简单题比例(0-100)
     */
    @TableField("difficulty_easy_rate")
    private Integer difficultyEasyRate;
    
    /**
     * 中等题比例(0-100)
     */
    @TableField("difficulty_medium_rate")
    private Integer difficultyMediumRate;
    
    /**
     * 困难题比例(0-100)
     */
    @TableField("difficulty_hard_rate")
    private Integer difficultyHardRate;
    
}
