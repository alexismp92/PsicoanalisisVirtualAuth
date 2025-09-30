package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.dao.repository.ILanguageRepo;
import com.psicovirtual.auth.entities.Language;
import com.psicovirtual.auth.exception.NotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class LanguageService {

    private final ILanguageRepo iLanguageRepo;

    /** Get for a language by its name
     * @param name
     * @return Language
     * @throws NotFoundException
     */
    public Language getLanguage(String name) throws NotFoundException {
        log.info("searching language: " + name);
        return this.iLanguageRepo.findByLanguageName(name).orElseThrow(()-> new NotFoundException("language " + name +  " not found"));
    }

}
