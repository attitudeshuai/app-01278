package com.fitness.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 课程Mapper
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 分页查询课程（带教练名）
     */
    IPage<Course> selectPageWithCoach(Page<Course> page, @Param("name") String name, @Param("type") String type, 
                                       @Param("coachId") Long coachId, @Param("status") Integer status);

    /**
     * 条件更新课程当前人数（防止并发超卖）
     * @param courseId 课程ID
     * @param delta 人数变化量（正数增加，负数减少）
     * @return 影响的行数
     */
    @Update("UPDATE course SET current_count = current_count + #{delta} " +
            "WHERE id = #{courseId} " +
            "AND (#{delta} < 0 OR current_count < max_capacity) " +
            "AND (current_count + #{delta}) >= 0")
    int updateCurrentCountWithCondition(@Param("courseId") Long courseId, @Param("delta") int delta);
}
