package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.User;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.exception.UserException;

import java.util.Collection;
import java.util.Set;

public interface IUser {

    Collection<User> getAllUsers();
    User getUserByUsernameOrEmail(String usernameOrEmail);
    User getByEmail(String email) throws NotFoundException;
    User saveUser(User user) throws UserException;
    User updateUser(User user);
    User updateRoles(String username, Set<String> roles) throws NotFoundException;
    User updateUserStatus(String username, String userStatus) throws NotFoundException;

}
