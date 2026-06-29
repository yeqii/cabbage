package com.cabbage.controller;

import com.cabbage.dal.entity.Department;
import com.cabbage.service.DepartmentService;
import com.cabbage.service.request.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部门管理", description = "部门的增删改查及批量操作")
@RestController
@RequestMapping("/api/dept")
public class DepartmentController {

    @Resource
    private DepartmentService departmentService;

    @Operation(summary = "分页查询部门")
    @PostMapping("/list")
    public Result<PageResult<Department>> list(@RequestBody PageDTO pageDTO) {
        return departmentService.list(pageDTO);
    }

    @Operation(summary = "条件查询部门")
    @PostMapping("/query")
    public Result<Department> query(@RequestBody Request<Department> request) {
        return departmentService.query(request);
    }

    @Operation(summary = "根据ID获取部门")
    @GetMapping("/get/{id}")
    public Result<Department> getById(
            @Parameter(description = "部门ID", required = true)
            @PathVariable Long id) {
        Department dept = departmentService.getById(id);
        if (dept == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(dept);
    }

    @Operation(summary = "根据父部门ID查询子部门")
    @GetMapping("/listByParent/{parentId}")
    public Result<List<Department>> listByParentId(
            @Parameter(description = "父部门ID", required = true)
            @PathVariable Long parentId) {
        return departmentService.listByParentId(parentId);
    }

    @Operation(summary = "创建部门")
    @PostMapping("/create")
    public Result<Department> create(@Valid @RequestBody Request<Department> request) {
        return departmentService.create(request);
    }

    @Operation(summary = "更新部门")
    @PostMapping("/update")
    public Result<Department> update(@Valid @RequestBody Request<Department> request) {
        if (request.getData() == null || request.getData().getId() == null) {
            throw new IllegalArgumentException("部门ID不能为空");
        }
        return departmentService.update(request);
    }

    @Operation(summary = "删除部门", description = "存在子部门时不允许删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(
            @Parameter(description = "部门ID", required = true)
            @PathVariable Long id) {
        return departmentService.delete(id);
    }

    // ==================== 批量操作 ====================

    @Operation(summary = "批量创建部门")
    @PostMapping("/batchCreate")
    public Result<List<Department>> batchCreate(@RequestBody List<Department> departments) {
        return departmentService.batchCreate(departments);
    }

    @Operation(summary = "批量更新部门")
    @PostMapping("/batchUpdate")
    public Result<Void> batchUpdate(@RequestBody List<Department> departments) {
        return departmentService.batchUpdate(departments);
    }

    @Operation(summary = "批量删除部门", description = "存在子部门的会被跳过")
    @DeleteMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        return departmentService.batchDelete(ids);
    }
}
