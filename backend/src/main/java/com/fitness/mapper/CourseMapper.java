package com.fitness.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
     * 条件更新课程当前人数（增加）
     * <p>
     * 仅当 current_count + delta &lt;= max_capacity 时才更新，保证并发安全。
     * 同时根据人数变化自动更新课程状态。
     * </p>
     * 
     * @param courseId 课程ID
     * @param delta 增加的人数（正数）
     * @return 影响的行数，1表示成功，0表示人数已满
     */
    int increaseCurrentCount(@Param("courseId") Long courseId, @Param("delta") int delta);

    /**
     * 条件更新课程当前人数（减少）
     * <p>
     * 仅当 current_count + delta &gt;= 0 时才更新，防止人数出现负数。
     * 同时根据人数变化自动更新课程状态。
     * </p>
     * 
     * @param courseId 课程ID
     * @param delta 减少的人数（负数，或传入正数后内部取反）
     * @return 影响的行数，1表示成功，0表示无需更新
     */
    int decreaseCurrentCount(@Param("courseId") Long courseId, @Param("delta") int delta);
}
