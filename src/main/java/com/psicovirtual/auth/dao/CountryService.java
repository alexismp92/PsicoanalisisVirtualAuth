package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.dao.repository.ICountryRepo;
import com.psicovirtual.auth.dto.auth.CountryDTO;
import com.psicovirtual.auth.entities.Country;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.mapper.IEntityMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class CountryService {

    ICountryRepo iCountryRepo;

    /**
     * Retrieve all countries from the database.
     *
     * @return a list of all Country entities
     */
    public List<Country> getAllCountries() {
        log.info("get all countries");
        return this.iCountryRepo.findAll();
    }

    /**
     * Find a country by its name.
     *
     * @param countryName the country name
     * @return an Optional containing the Country if found, or empty if not found
     */
    public Country getCountryByName(String countryName) throws NotFoundException {
        log.info("search country with name " + countryName);
        return this.iCountryRepo.findByCountryName(countryName).orElseThrow(()-> new NotFoundException("country " + countryName + " not found"));
    }

    /**
     * Save a country to the database.
     *
     * @param country the Country entity to be saved
     * @return the saved Country entity
     */
    public Country saveCountry(Country country){
        log.info("saving country " + country);
        return this.iCountryRepo.save(country);
    }


}
