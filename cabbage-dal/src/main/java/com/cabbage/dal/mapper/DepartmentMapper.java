package com.cabbage.dal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cabbage.dal.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 部门表 Mapper 接口
 * </p>
 *
 * @author cabbage
 * @since 2026-06-27
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

}
