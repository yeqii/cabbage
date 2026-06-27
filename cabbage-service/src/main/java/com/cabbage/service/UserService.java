package com.cabbage.service;

import com.cabbage.dal.entity.User;
import com.cabbage.service.request.*;

public interface UserService {

    Result<PageResult<User>> list(PageDTO pageDTO);

    Result<User> query(Request<User> request);

    Result<User> getById(Long id);

    Result<User> create(Request<User> request);

    Result<User> update(Request<User> request);

    Result<Void> delete(Long id);
}
