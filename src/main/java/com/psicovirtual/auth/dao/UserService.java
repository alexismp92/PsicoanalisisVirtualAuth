package com.psicovirtual.auth.dao;

import com.psicovirtual.auth.dto.auth.EducationRegDTO;
import com.psicovirtual.auth.dto.auth.PhoneRegDTO;
import com.psicovirtual.auth.dto.user.UserDTO;
import com.psicovirtual.auth.entities.*;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.exception.UserException;
import com.psicovirtual.auth.dao.repository.IUser;
import com.psicovirtual.auth.dao.repository.IUserRepo;
import com.psicovirtual.auth.mapper.IEntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static com.psicovirtual.auth.utils.Constants.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements IUser {

    private final IUserRepo iUserRepo;
    private final RoleService roleService;
    private final UserStatusService userStatusService;
    private final CountryService countryService;
    private final PhoneTypeService phoneTypeService;
    private final DegreeService degreeService;

    @Override
    public Collection<User> getAllUsers() {
        log.info("get all users by default");
        return this.iUserRepo.findAll();
    }

    public Page<UserDTO> getAllTherapist(Pageable pageable){
        log.info("get all users");
        return this.iUserRepo.findByTherapistRole(pageable).map(IEntityMapper.INSTANCE::entityToUserDTO);
    }

    public UserDTO getUserById(long userId) throws UserException {

        try {
            log.info("get user by id: " + userId);
            return this.iUserRepo.findById(userId).map(IEntityMapper.INSTANCE::entityToUserDTO).orElseThrow(()-> new NotFoundException("user with id " + userId + " not found"));
        }catch (NotFoundException ex) {
            throw new UserException(ex.getMessage());
        }
    }

    @Override
    public User getUserByUsernameOrEmail(String usernameOrEmail) {
        log.info("get user by username or email: " + usernameOrEmail);
        User user;
        if(usernameOrEmail.contains(AT)){
            user = this.iUserRepo.findByEmail(usernameOrEmail).orElseThrow(()-> new BadCredentialsException(INVALID_LOGIN_MSG));
        }else{
            user = this.iUserRepo.findByUsername(usernameOrEmail).orElseThrow(()-> new BadCredentialsException(INVALID_LOGIN_MSG));
        }

        return user;
    }

    @Override
    public User getByEmail(String email) throws NotFoundException{
        log.info("getting user registered with email" + email);

        return  this.iUserRepo.findByEmail(email).orElseThrow(()-> new NotFoundException("email not found"));
    }

    @Override
    public User saveUser(User user) throws UserException {
        log.info("save user " + user.getUsername());
        User existingUsername = this.iUserRepo.findByUsername(user.getUsername()).orElse(null);
        User existingEmail = this.iUserRepo.findByEmail(user.getEmail()).orElse(null);
        if (existingUsername != null){
            throw new UserException("username already registered");
        }
        if (existingEmail != null){
            throw new UserException("email already registered");
        }

        return this.iUserRepo.save(user);
    }

    @Transactional
    public UserDTO updateUser(long userId, Set<String> documents) throws UserException {
        log.info("update user " + userId);
        UserDTO updatedUserDTO;
        try{
            var userToUpdate = this.iUserRepo.findById(userId).orElseThrow(()-> new NotFoundException("user with id " + userId + " not found"));
            var documentEntity = buildDocuments(documents);
            userToUpdate.setDocuments(documentEntity);
            var updateUser = updateUser(userToUpdate);
            updatedUserDTO = IEntityMapper.INSTANCE.entityToUserDTO(updateUser);

        }catch (NotFoundException ex){
            throw new UserException(ex.getMessage());
        }

        return updatedUserDTO;
    }

    @Transactional
    public UserDTO updateUser(long userId, UserDTO userDTO) throws UserException {
        log.info("update user " + userDTO);

        try{
            this.iUserRepo.findById(userId).orElseThrow(()-> new NotFoundException("user with id " + userId + " not found"));
        }catch (NotFoundException ex){
            throw new UserException(ex.getMessage());
        }

        var user = IEntityMapper.INSTANCE.userDTOToUser(userDTO);
        var updateUser = updateUser(user);
        var updatedUserDTO = IEntityMapper.INSTANCE.entityToUserDTO(updateUser);
        return updatedUserDTO;
    }

    @Override
    public User updateUser(User user) {
        log.info("update user " + user.getUsername());
        return this.iUserRepo.save(user);
    }


    @Override
    public User updateRoles(String username, Set<String> roles) throws NotFoundException {
        log.info("update roles for username " + username);
        var user = getUserByUsernameOrEmail(username);

        Set<Role> updatedRoles = new HashSet<>();
        for(String role: roles){
            Role userRole = this.roleService.getRole(role);
            updatedRoles.add(userRole);
        }
        user.getRoles().retainAll(updatedRoles);

        return updateUser(user);
    }

    public User updateUserStatus(String username, String userStatus) throws NotFoundException {
        log.info("update user status for username " + username);
        var user = getUserByUsernameOrEmail(username);
        var updatedStatus = this.userStatusService.getUserStatus(userStatus);
        user.setStatus(updatedStatus);
        return updateUser(user);
    }

    /** Build Phone entities from a set of PhoneRegDTOs
     *
     * @param phoneDTOList Set of PhoneRegDTOs
     * @return Set of Phone entities
     * @throws NotFoundException if a country or phone type is not found
     */
    public Set<Phone> buildPhones(Set<PhoneRegDTO> phoneDTOList) throws NotFoundException {
        Set<Phone> phones = new HashSet<>();
        for(var phone : phoneDTOList){
            var phoneCountry = this.countryService.getCountryByName(phone.getCountry());
            var phoneType = this.phoneTypeService.getPhoneType(phone.getPhoneType().name());
            var phoneNumber = phone.getPhoneNumber();
            phones.add(Phone.builder().phoneId(phone.getPhoneId()).
                    country(phoneCountry).phoneType(phoneType).phoneNumber(phoneNumber).
                    build());
        }
        return phones;
    }

    /** Build Document entities from a set of document locations
     *
     * @param documentsList Set of document locations as strings
     * @return Set of Document entities
     */
    public Set<Document> buildDocuments(Set<String> documentsList){
        Set<Document> documents = new HashSet<>();
        for(var document : documentsList){
            documents.add(Document.builder().location(document).build());
        }
        return documents;
    }

    /** Build Education entities from a set of EducationDTOs
     *
     * @param educationList Set of EducationDTOs
     * @return Set of Education entities
     * @throws NotFoundException if a degree is not found
     */
    public Set<Education> buildEducations(Set<EducationRegDTO> educationList) throws NotFoundException {
        Set<Education> educations = new HashSet<>();
        for(var education : educationList){
            var degree = this.degreeService.getDegree(education.getDegree().name());
            educations.add(Education.builder().educationId(education.getEducationId()).
                    fieldOfStudy(education.getFieldOfStudy()).degree(degree).build());
        }
        return educations;
    }


}
