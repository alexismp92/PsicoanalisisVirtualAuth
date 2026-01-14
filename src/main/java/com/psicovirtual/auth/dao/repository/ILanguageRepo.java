package com.psicovirtual.auth.dao.repository;

import com.psicovirtual.auth.entities.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ILanguageRepo extends JpaRepository<Language, Long> {

    @Transactional(readOnly = true)
    Optional<Language> findByLanguageName(String name);
}
