package com.cabbage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cabbage.dal.entity.Department;
import com.cabbage.service.request.*;

import java.util.List;

public interface DepartmentService extends IService<Department> {

    Result<PageResult<Department>> list(PageDTO pageDTO);

    Result<Department> query(Request<Department> request);

    Result<Department> create(Request<Department> request);

    Result<Department> update(Request<Department> request);

    Result<Void> delete(Long id);

    /**
     * 批量创建部门
     */
    Result<List<Department>> batchCreate(List<Department> departments);

    /**
     * 批量更新部门
     */
    Result<Void> batchUpdate(List<Department> departments);

    /**
     * 批量删除部门（存在子部门的跳过）
     */
    Result<Void> batchDelete(List<Long> ids);

    /**
     * 根据父部门ID查询子部门列表
     */
    Result<List<Department>> listByParentId(Long parentId);
}
