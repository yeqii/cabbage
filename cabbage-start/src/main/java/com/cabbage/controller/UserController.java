package com.cabbage.controller;

import com.cabbage.dal.entity.User;
import com.cabbage.service.UserService;
import com.cabbage.service.request.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户管理", description = "用户的增删改查及批量操作")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @Operation(summary = "分页查询用户")
    @PostMapping("/list")
    public Result<PageResult<User>> list(@RequestBody PageDTO pageDTO) {
        return userService.list(pageDTO);
    }

    @Operation(summary = "条件查询用户")
    @PostMapping("/query")
    public Result<User> query(@RequestBody Request<User> request) {
        return userService.query(request);
    }

    @Operation(summary = "根据ID获取用户")
    @GetMapping("/get/{id}")
    public Result<User> getById(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(user);
    }

    @Operation(summary = "创建用户")
    @PostMapping("/create")
    public Result<User> create(@Valid @RequestBody Request<User> request) {
        return userService.create(request);
    }

    @Operation(summary = "更新用户")
    @PostMapping("/update")
    public Result<User> update(@Valid @RequestBody Request<User> request) {
        if (request.getData() == null || request.getData().getId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userService.update(request);
    }

    @Operation(summary = "删除用户", description = "根据ID删除指定用户")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        return userService.delete(id);
    }

    // ==================== 批量操作 ====================

    @Operation(summary = "批量创建用户")
    @PostMapping("/batchCreate")
    public Result<List<User>> batchCreate(@RequestBody List<User> users) {
        return userService.batchCreate(users);
    }

    @Operation(summary = "批量更新用户")
    @PostMapping("/batchUpdate")
    public Result<Void> batchUpdate(@RequestBody List<User> users) {
        return userService.batchUpdate(users);
    }

    @Operation(summary = "批量删除用户")
    @DeleteMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        return userService.batchDelete(ids);
    }
}
