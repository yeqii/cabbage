package com.cabbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cabbage.dal.entity.Department;
import com.cabbage.dal.mapper.DepartmentMapper;
import com.cabbage.service.DepartmentService;
import com.cabbage.service.annotation.TimeLog;
import com.cabbage.service.request.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    @TimeLog
    public Result<PageResult<Department>> list(PageDTO pageDTO) {
        Page<Department> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize())
;
        // 不需要total
        page.setSearchCount(false);
        Page<Department> result = this.page(page,
                new LambdaQueryWrapper<Department>().orderByAsc(Department::getSortOrder));

        PageResult<Department> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                (int) result.getCurrent(),
                (int) result.getSize(),
                (int) result.getPages()
        );
        return Result.success(pageResult);
    }

    @Override
    @TimeLog
    public Result<Department> query(Request<Department> request) {
        Department condition = request.getData();
        Department dept = this.lambdaQuery()
                .like(condition != null && StringUtils.isNotBlank(condition.getName()),
                        Department::getName, condition != null ? condition.getName() : null)
                .eq(condition != null && StringUtils.isNotBlank(condition.getCode()),
                        Department::getCode, condition != null ? condition.getCode() : null)
                .eq(condition != null && condition.getLevel() != null,
                        Department::getLevel, condition != null ? condition.getLevel() : null)
                .eq(condition != null && condition.getParentId() != null,
                        Department::getParentId, condition != null ? condition.getParentId() : null)
                .eq(condition != null && condition.getStatus() != null,
                        Department::getStatus, condition != null ? condition.getStatus() : null)
                .last("LIMIT 1")
                .one();
        if (dept == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(dept);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Department> create(Request<Department> request) {
        Department dept = request.getData();
        log.info("创建部门: name={}", dept.getName());
        // IService.save() 替代 mapper.insert()
        this.save(dept);
        log.info("部门创建成功: id={}", dept.getId());
        return Result.success("创建成功", dept);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Department> update(Request<Department> request) {
        Department dept = request.getData();
        if (dept == null || dept.getId() == null) {
            log.warn("更新部门失败: 部门ID为空");
            return Result.error(ResultCode.PARAM_ERROR, "部门ID不能为空");
        }
        // 检查部门是否存在
        Department existing = this.getById(dept.getId());
        if (existing == null) {
            log.warn("更新部门失败: 部门不存在, id={}", dept.getId());
            return Result.error(ResultCode.NOT_FOUND);
        }
        this.lambdaUpdate()
                .eq(Department::getId, dept.getId())
                .set(StringUtils.isNotBlank(dept.getName()), Department::getName, dept.getName())
                .set(StringUtils.isNotBlank(dept.getCode()), Department::getCode, dept.getCode())
                .set(dept.getLevel() != null, Department::getLevel, dept.getLevel())
                .set(dept.getParentId() != null, Department::getParentId, dept.getParentId())
                .set(dept.getSortOrder() != null, Department::getSortOrder, dept.getSortOrder())
                .set(StringUtils.isNotBlank(dept.getLeader()), Department::getLeader, dept.getLeader())
                .set(dept.getStatus() != null, Department::getStatus, dept.getStatus())
                .update();
        log.info("部门更新成功: id={}", dept.getId());
        return Result.success("更新成功", this.getById(dept.getId()));
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        log.info("删除部门: id={}", id);
        // lambdaQuery 检查子部门
        long childCount = this.lambdaQuery()
                .eq(Department::getParentId, id)
                .count();
        if (childCount > 0) {
            log.warn("删除部门失败: 存在子部门, id={}", id);
            return Result.error(ResultCode.PARAM_ERROR, "该部门下存在子部门，无法删除");
        }
        // IService.removeById() 替代 mapper.deleteById()
        if (this.removeById(id)) {
            log.info("部门删除成功: id={}", id);
            return Result.success("删除成功", null);
        }
        log.warn("删除部门失败: 部门不存在, id={}", id);
        return Result.error(ResultCode.NOT_FOUND);
    }

    // ==================== 批量操作 ====================

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<List<Department>> batchCreate(List<Department> departments) {
        if (departments == null || departments.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "部门列表不能为空");
        }
        log.info("批量创建部门: count={}", departments.size());
        // IService.saveBatch() 批量插入
        this.saveBatch(departments);
        log.info("批量创建部门成功: count={}", departments.size());
        return Result.success("批量创建成功", departments);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchUpdate(List<Department> departments) {
        if (departments == null || departments.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "部门列表不能为空");
        }
        log.info("批量更新部门: count={}", departments.size());
        // IService.updateBatchById() 批量更新
        this.updateBatchById(departments);
        log.info("批量更新部门成功: count={}", departments.size());
        return Result.success("批量更新成功", null);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "ID列表不能为空");
        }
        log.info("批量删除部门: ids={}", ids);
        // 检查所有待删除部门是否有子部门
        List<Long> skipped = new ArrayList<>();
        List<Long> deletable = new ArrayList<>();
        for (Long id : ids) {
            long childCount = this.lambdaQuery()
                    .eq(Department::getParentId, id)
                    .count();
            if (childCount > 0) {
                skipped.add(id);
            } else {
                deletable.add(id);
            }
        }
        if (!deletable.isEmpty()) {
            // IService.removeBatchByIds() 批量删除
            this.removeBatchByIds(deletable);
            log.info("批量删除部门成功: count={}", deletable.size());
        }
        if (!skipped.isEmpty()) {
            log.warn("以下部门存在子部门，已跳过: {}", skipped);
            return Result.error(ResultCode.PARAM_ERROR,
                    "部分部门存在子部门已跳过，ids=" + skipped);
        }
        return Result.success("批量删除成功", null);
    }

    @Override
    @TimeLog
    public Result<List<Department>> listByParentId(Long parentId) {
        // lambdaQuery 链式查询
        List<Department> list = this.lambdaQuery()
                .eq(Department::getParentId, parentId)
                .orderByAsc(Department::getSortOrder)
                .list();
        return Result.success(list);
    }
}
