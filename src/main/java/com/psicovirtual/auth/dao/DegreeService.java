package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.dao.repository.IDegreeRepo;
import com.psicovirtual.auth.entities.Degree;
import com.psicovirtual.auth.entities.PhoneType;
import com.psicovirtual.auth.exception.NotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class DegreeService {

    private final IDegreeRepo iDegreeRepo;

    /** Get for an education level by its name
     * @param name
     * @return PhoneType
     * @throws NotFoundException
     */
    public Degree getDegree(String name) throws NotFoundException {
        log.info("searching education level: " + name);
        return this.iDegreeRepo.findByDegreeName(name).orElseThrow(()-> new NotFoundException("degree " + name +  " not found"));
    }

}
