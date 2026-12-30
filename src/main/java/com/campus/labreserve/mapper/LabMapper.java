package com.campus.labreserve.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.labreserve.entity.Lab;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface LabMapper extends BaseMapper<Lab> {

    /** 事务内对实验室行加排他锁，使同一实验室的预约提交串行化（设计文档 2.8 节）。 */
    @Select("SELECT * FROM lab WHERE id = #{id} FOR UPDATE")
    Lab selectForUpdate(@Param("id") Long id);

    /** 未删除记录中的名称唯一性校验，排除自身（修改场景）。 */
    @Select("SELECT COUNT(1) FROM lab WHERE lab_name = #{labName} AND deleted = 0 AND (#{excludeId} IS NULL OR id <> #{excludeId})")
    int countByNameActive(@Param("labName") String labName, @Param("excludeId") Long excludeId);

    @Update("UPDATE lab SET deleted = 1 WHERE id = #{id}")
    int logicDelete(@Param("id") Long id);
}
