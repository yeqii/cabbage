package com.cabbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cabbage.dal.entity.User;
import com.cabbage.dal.mapper.UserMapper;
import com.cabbage.service.UserService;
import com.cabbage.service.annotation.TimeLog;
import com.cabbage.service.request.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    @TimeLog
    public Result<PageResult<User>> list(PageDTO pageDTO) {
        Page<User> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        Page<User> result = this.page(page,
                new LambdaQueryWrapper<User>().orderByDesc(User::getId));

        PageResult<User> pageResult = new PageResult<>(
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
    public Result<User> query(Request<User> request) {
        User condition = request.getData();
        User user = this.lambdaQuery()
                .like(condition != null && StringUtils.isNotBlank(condition.getUsername()),
                        User::getUsername, condition != null ? condition.getUsername() : null)
                .eq(condition != null && StringUtils.isNotBlank(condition.getEmail()),
                        User::getEmail, condition != null ? condition.getEmail() : null)
                .eq(condition != null && condition.getRole() != null,
                        User::getRole, condition != null ? condition.getRole() : null)
                .eq(condition != null && condition.getAge() != null,
                        User::getAge, condition != null ? condition.getAge() : null)
                .last("LIMIT 1")
                .one();
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(user);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<User> create(Request<User> request) {
        User user = request.getData();
        log.info("创建用户: username={}", user.getUsername());
        this.save(user);
        log.info("用户创建成功: id={}", user.getId());
        return Result.success("创建成功", user);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<User> update(Request<User> request) {
        User user = request.getData();
        if (user == null || user.getId() == null) {
            log.warn("更新用户失败: 用户ID为空");
            return Result.error(ResultCode.PARAM_ERROR, "用户ID不能为空");
        }
        User existing = this.getById(user.getId());
        if (existing == null) {
            log.warn("更新用户失败: 用户不存在, id={}", user.getId());
            return Result.error(ResultCode.NOT_FOUND);
        }
        this.lambdaUpdate()
                .eq(User::getId, user.getId())
                .set(StringUtils.isNotBlank(user.getUsername()), User::getUsername, user.getUsername())
                .set(StringUtils.isNotBlank(user.getEmail()), User::getEmail, user.getEmail())
                .set(user.getAge() != null, User::getAge, user.getAge())
                .set(user.getRole() != null, User::getRole, user.getRole())
                .set(user.getDeptId() != null, User::getDeptId, user.getDeptId())
                .update();
        log.info("用户更新成功: id={}", user.getId());
        return Result.success("更新成功", this.getById(user.getId()));
    }

    @Override
    @TimeLog
    public Result<Void> delete(Long id) {
        log.info("删除用户: id={}", id);
        if (this.removeById(id)) {
            log.info("用户删除成功: id={}", id);
            return Result.success("删除成功", null);
        }
        log.warn("删除用户失败: 用户不存在, id={}", id);
        return Result.error(ResultCode.NOT_FOUND);
    }

    // ==================== 批量操作 ====================

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<List<User>> batchCreate(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "用户列表不能为空");
        }
        log.info("批量创建用户: count={}", users.size());
        this.saveBatch(users);
        log.info("批量创建用户成功: count={}", users.size());
        return Result.success("批量创建成功", users);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchUpdate(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "用户列表不能为空");
        }
        log.info("批量更新用户: count={}", users.size());
        this.updateBatchById(users);
        log.info("批量更新用户成功: count={}", users.size());
        return Result.success("批量更新成功", null);
    }

    @Override
    @TimeLog
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR, "ID列表不能为空");
        }
        log.info("批量删除用户: ids={}", ids);
        this.removeBatchByIds(ids);
        log.info("批量删除用户成功: count={}", ids.size());
        return Result.success("批量删除成功", null);
    }
}
