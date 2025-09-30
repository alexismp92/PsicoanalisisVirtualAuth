package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IRoleRepo extends JpaRepository<Role,Long> {

    @Transactional(readOnly = true)
    Optional<Role> findByRoleName(String name);
}
