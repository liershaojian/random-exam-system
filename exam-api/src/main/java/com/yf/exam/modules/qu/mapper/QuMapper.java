package com.yf.exam.modules.qu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yf.exam.modules.qu.dto.QuDTO;
import com.yf.exam.modules.qu.dto.export.QuExportDTO;
import com.yf.exam.modules.qu.dto.request.QuQueryReqDTO;
import com.yf.exam.modules.qu.entity.Qu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* <p>
* 问题题目Mapper
* </p>
*
* @author 聪明笨狗
* @since 2020-05-25 13:23
*/
public interface QuMapper extends BaseMapper<Qu> {



    /**
     * 随机抽取题库的数据
     * @param repoId
     * @param quType
     * @param level
     * @param excludes 要排除的ID列表
     * @param size
     * @return
     */
    List<Qu> listByRandom(@Param("repoId") String repoId,
                          @Param("quType") Integer quType,
                          @Param("excludes") List<String> excludes,
                          @Param("size") Integer size);

    /**
     * 按难度随机抽取题目
     * @param repoId 题库ID
     * @param quType 题目类型
     * @param difficulty 难度等级（1-5）
     * @param excludes 排除的题目ID列表
     * @param size 抽取数量
     * @return 题目列表
     */
    List<Qu> listByDifficultyRandom(@Param("repoId") String repoId,
                                    @Param("quType") Integer quType,
                                    @Param("difficulty") Integer difficulty,
                                    @Param("excludes") List<String> excludes,
                                    @Param("size") Integer size);

    /**
     * 智能随机抽题：综合考虑难度、使用频率、正确率
     * @param repoId 题库ID
     * @param quType 题目类型
     * @param difficulty 难度等级
     * @param excludes 排除的题目ID列表
     * @param size 抽取数量
     * @return 题目列表
     */
    List<Qu> listByIntelligentRandom(@Param("repoId") String repoId,
                                     @Param("quType") Integer quType,
                                     @Param("difficulty") Integer difficulty,
                                     @Param("excludes") List<String> excludes,
                                     @Param("size") Integer size);

    /**
     * 统计题库中各难度题目的数量
     * @param repoId 题库ID
     * @param quType 题目类型
     * @param difficulty 难度等级
     * @return 题目数量
     */
    Integer countByDifficulty(@Param("repoId") String repoId,
                             @Param("quType") Integer quType,
                             @Param("difficulty") Integer difficulty);

    /**
     * 查找导出列表
     * @param query
     * @return
     */
    List<QuExportDTO> listForExport(@Param("query") QuQueryReqDTO query);

    /**
     * 分页查找
     * @param page
     * @param query
     * @return
     */
    IPage<QuDTO> paging(Page page, @Param("query") QuQueryReqDTO query);


}
