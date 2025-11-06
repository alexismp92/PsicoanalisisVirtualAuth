package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.dao.repository.IPhoneTypeRepo;
import com.psicovirtual.auth.entities.PhoneType;
import com.psicovirtual.auth.exception.NotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class PhoneTypeService {

    private final IPhoneTypeRepo iPhoneTypeRepo;

    /** Get for a phone type by its name
     * @param name
     * @return PhoneType
     * @throws NotFoundException
     */
    public PhoneType getPhoneType(String name) throws NotFoundException {
        log.info("searching phone type: " + name);
        return this.iPhoneTypeRepo.findByPhoneType(name).orElseThrow(()-> new NotFoundException("phone type " + name +  " not found"));
    }




}
