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
     * 原子增加课程人数（仅当未满时更新成功）
     * <p>
     * 通过数据库条件更新保证 current_count + delta 不超过 max_capacity，
     * 避免并发预约下的超卖。返回受影响行数：1 表示更新成功，0 表示课程已满。
     * </p>
     * <p>
     * status 字段先于 current_count 赋值，CASE 中引用的 current_count 为更新前的旧值，
     * 因此 current_count + #{delta} 即为更新后的新人数，与 MySQL 左到右求值及标准 SQL 旧值语义均一致。
     * </p>
     *
     * @param courseId 课程ID
     * @param delta    增加的人数（正数）
     * @return 受影响行数（0 表示课程已满，更新未生效）
     */
    @Update({
            "UPDATE course",
            "SET status = CASE WHEN current_count + #{delta} >= max_capacity THEN 2 ELSE status END,",
            "    current_count = current_count + #{delta},",
            "    update_time = NOW()",
            "WHERE id = #{courseId} AND current_count + #{delta} <= max_capacity"
    })
    int incrementCountIfNotFull(@Param("courseId") Long courseId, @Param("delta") int delta);

    /**
     * 原子减少课程人数（兜底为0，并在已满时恢复为正常状态）
     * <p>
     * 取消预约时调用，人数减至最小为0；若课程原为已满(2)且减后人数低于上限，则恢复为正常(1)。
     * </p>
     *
     * @param courseId 课程ID
     * @param delta   减少的人数（正数）
     * @return 受影响行数
     */
    @Update({
            "UPDATE course",
            "SET status = CASE WHEN GREATEST(current_count - #{delta}, 0) < max_capacity AND status = 2 THEN 1 ELSE status END,",
            "    current_count = GREATEST(current_count - #{delta}, 0),",
            "    update_time = NOW()",
            "WHERE id = #{courseId}"
    })
    int decrementCount(@Param("courseId") Long courseId, @Param("delta") int delta);
}
