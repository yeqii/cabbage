package com.cabbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cabbage.dal.entity.User;
import com.cabbage.dal.mapper.UserMapper;
import com.cabbage.service.UserService;
import com.cabbage.service.annotation.*;
import com.cabbage.service.request.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    @TimeLog
    public Result<PageResult<User>> list(PageDTO pageDTO) {
        Page<User> page = new Page<>(pageDTO.getPageNum(), pageDTO.getPageSize());

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getId);

        Page<User> result = userMapper.selectPage(page, wrapper);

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
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (condition != null) {
            wrapper.like(StringUtils.isNotBlank(condition.getUsername()), User::getUsername, condition.getUsername())
                    .eq(StringUtils.isNotBlank(condition.getEmail()), User::getEmail, condition.getEmail())
                    .eq(condition.getRole() != null, User::getRole, condition.getRole())
                    .eq(condition.getAge() != null, User::getAge, condition.getAge());
        }
        wrapper.last("LIMIT 1");
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(user);
    }

    @Override
    @TimeLog
    public Result<User> getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND);
        }
        return Result.success(user);
    }

    @Override
    @TimeLog
    public Result<User> create(Request<User> request) {
        User user = request.getData();
        log.info("创建用户: username={}", user.getUsername());
        userMapper.insert(user);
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
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            log.warn("更新用户失败: 用户不存在, id={}", user.getId());
            return Result.error(ResultCode.NOT_FOUND);
        }
        if (StringUtils.isNotBlank(user.getUsername())) existing.setUsername(user.getUsername());
        if (StringUtils.isNotBlank(user.getEmail())) existing.setEmail(user.getEmail());
        if (user.getAge() != null) existing.setAge(user.getAge());
        if (user.getRole() != null) existing.setRole(user.getRole());
        userMapper.updateById(existing);
        log.info("用户更新成功: id={}", existing.getId());
        return Result.success("更新成功", existing);
    }

    @Override
    @TimeLog
    public Result<Void> delete(Long id) {
        log.info("删除用户: id={}", id);
        if (userMapper.deleteById(id) > 0) {
            log.info("用户删除成功: id={}", id);
            return Result.success("删除成功", null);
        }
        log.warn("删除用户失败: 用户不存在, id={}", id);
        return Result.error(ResultCode.NOT_FOUND);
    }
}
