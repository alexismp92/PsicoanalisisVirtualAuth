package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IUserStatusRepo extends JpaRepository<UserStatus, Long> {
    @Transactional(readOnly = true)
    Optional<UserStatus> findByStatusName(String statusName);
}
