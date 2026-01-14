package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.entities.Role;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.dao.repository.IRoleRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoleService {
    private final IRoleRepo iRoleRepo;

    public Role getRole(String roleName) throws NotFoundException {
        log.info("searching role: " + roleName);
        return this.iRoleRepo.findByRoleName(roleName).orElseThrow(() -> new NotFoundException("role " + roleName + " not found"));
    }

    public Collection<Role> getRoles(){
        log.info("searching all roles");
        return this.iRoleRepo.findAll();
    }
}
