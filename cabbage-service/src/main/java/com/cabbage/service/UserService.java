package com.cabbage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cabbage.dal.entity.User;
import com.cabbage.service.request.*;

import java.util.List;

public interface UserService extends IService<User> {

    Result<PageResult<User>> list(PageDTO pageDTO);

    Result<User> query(Request<User> request);

    Result<User> create(Request<User> request);

    Result<User> update(Request<User> request);

    Result<Void> delete(Long id);

    /**
     * 批量创建用户
     */
    Result<List<User>> batchCreate(List<User> users);

    /**
     * 批量更新用户
     */
    Result<Void> batchUpdate(List<User> users);

    /**
     * 批量删除用户
     */
    Result<Void> batchDelete(List<Long> ids);
}
