package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.entities.Role;
import com.psicovirtual.auth.entities.User;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.exception.UserException;
import com.psicovirtual.auth.interfaces.IUser;
import com.psicovirtual.auth.dao.repository.IUserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static com.psicovirtual.auth.utils.Constants.AT;
import static com.psicovirtual.auth.utils.Constants.FORBIDDEN_MSG;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements IUser {

    private final IUserRepo iUserRepo;
    private final RoleService roleService;
    private final UserStatusService userStatusService;

    @Override
    public Collection<User> getAllUsers(){
        log.info("get all users");
        return this.iUserRepo.findAll();
    }

    @Override
    public User getUserByUsernameOrEmail(String usernameOrEmail) {
        log.info("get user by username or email: " + usernameOrEmail);
        User user;
        if(usernameOrEmail.contains(AT)){
            user = this.iUserRepo.findByEmail(usernameOrEmail).orElseThrow(()-> new UsernameNotFoundException(FORBIDDEN_MSG));
        }else{
            user = this.iUserRepo.findByUsername(usernameOrEmail).orElseThrow(()-> new UsernameNotFoundException(FORBIDDEN_MSG));
        }

        return user;
    }

    @Override
    public User getByEmail(String email) throws NotFoundException{
        log.info("getting user registered with email" + email);

        return  this.iUserRepo.findByEmail(email).orElseThrow(()-> new NotFoundException("email not found"));
    }

    @Override
    public User saveUser(User user) throws UserException {
        log.info("save user " + user.getUsername());
        User existingUsername = this.iUserRepo.findByUsername(user.getUsername()).orElse(null);
        User existingEmail = this.iUserRepo.findByEmail(user.getEmail()).orElse(null);
        if (existingUsername != null){
            throw new UserException("username already registered");
        }
        if (existingEmail != null){
            throw new UserException("email already registered");
        }

        return this.iUserRepo.save(user);
    }

    @Override
    public User updateUser(User user) {
        log.info("update user " + user.getUsername());
        return this.iUserRepo.save(user);
    }

    @Override
    public User updateRoles(String username, Set<String> roles) throws NotFoundException {
        log.info("update roles for username " + username);
        var user = getUserByUsernameOrEmail(username);

        Set<Role> updatedRoles = new HashSet<>();
        for(String role: roles){
            Role userRole = this.roleService.getRole(role);
            updatedRoles.add(userRole);
        }
        user.getRoles().retainAll(updatedRoles);

        return updateUser(user);
    }

    @Override
    public User updateUserStatus(String username, String userStatus) throws NotFoundException {
        log.info("update user status for username " + username);
        var user = getUserByUsernameOrEmail(username);
        var updatedStatus = this.userStatusService.getUserStatus(userStatus);
        user.setStatus(updatedStatus);
        return updateUser(user);
    }



}
