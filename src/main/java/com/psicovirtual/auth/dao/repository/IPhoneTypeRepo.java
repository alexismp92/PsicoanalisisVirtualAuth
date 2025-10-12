package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.PhoneType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface IPhoneTypeRepo extends JpaRepository<PhoneType, Long> {

    @Transactional(readOnly = true)
    Optional<PhoneType> findByPhoneType(String phoneType);
}
