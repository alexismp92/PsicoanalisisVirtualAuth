package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.PasswordResetToken;
import com.psicovirtual.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface IPasswordResetTokenRepo extends JpaRepository<PasswordResetToken, Long> {

    @Transactional(readOnly = true)
    Optional<PasswordResetToken> findByTokenId(Long tokenId);
    @Transactional(readOnly = true)
    Optional<PasswordResetToken> findByToken(String token);
    @Transactional(readOnly = true)
    Optional<PasswordResetToken> findByUser(User user);

    void deleteByUser(User user);

}
