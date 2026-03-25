package com.mitocode.academy.service;

import com.mitocode.academy.model.User;
import reactor.core.publisher.Mono;

public interface IUserService extends ICRUD<User, String> {
    Mono<User> findOneByUsername(String username);
}
