package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.exceptions.AuthenticationException;
import com.ecommerce.exceptions.UserAlreadyExistsException;

public interface IAuthService {
    User login(String username, String password) throws AuthenticationException;
    User register(String username, String password, String fullName) throws UserAlreadyExistsException;
}
