package com.cabbage.service.impl;

import com.cabbage.dal.entity.Department;
import com.cabbage.dal.mapper.DepartmentMapper;
import com.cabbage.service.DepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author cabbage
 * @since 2026-06-27
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

}
