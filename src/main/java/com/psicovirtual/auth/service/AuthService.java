package com.psicovirtual.auth.service;

import com.psicovirtual.auth.component.CompanyProperties;
import com.psicovirtual.auth.dao.*;
import com.psicovirtual.auth.dto.email.EmailRequestDTO;
import com.psicovirtual.auth.entities.*;
import com.psicovirtual.auth.mapper.IEntityMapper;
import com.psicovirtual.auth.utils.enums.*;
import com.psicovirtual.auth.exception.NotFoundException;
import com.psicovirtual.auth.exception.UserException;
import com.psicovirtual.auth.dto.auth.AuthRequest;
import com.psicovirtual.auth.dto.auth.AuthResponse;
import com.psicovirtual.auth.dto.auth.UserRegistrationDTO;
import com.psicovirtual.auth.dto.auth.UpdPwdRequest;
import com.psicovirtual.auth.service.email.imp.EmailService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static com.psicovirtual.auth.utils.Constants.BEARER;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final RoleService roleService;
    private final LanguageService languageService;
    private final UserStatusService userStatusService;
    private final CountryService countryService;
    private final PhoneTypeService phoneTypeService;
    private final DegreeService degreeService;
    private final AuthenticationManager authenticationManager;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenService passwordResetTokenService;
    @Value("${security.jwt.expiration-time}")
    private long jwtExpirationTime;
    @Value("${security.jwt.refresh-expiration-time}")
    private long jwtRefreshExpirationTime;
    @Value("${app.reset-pwd-token-time}")
    private long resetPasswordTokenTime;

    private final CompanyProperties companyProperties;
    private final EmailService emailService;

    /** Method to register a new user
     * @param userRegistrationDTO
     * @param issuer
     * @return
     * @throws UserException
     */
    public AuthResponse register(UserRegistrationDTO userRegistrationDTO, String issuer) throws UserException {
        log.info("register user: " + userRegistrationDTO.getEmail());
        String jwt;
        String refreshJwt;
        Set<Role> roles = new HashSet<>();

        try{
            validateTherapistFields(userRegistrationDTO);

            log.info("role to find: " + userRegistrationDTO.getRole());

            var role = this.roleService.getRole(userRegistrationDTO.getRole().name());

            var language = this.languageService.getLanguage(userRegistrationDTO.getLanguage().name());

            if(RoleEnum.USER.name().equalsIgnoreCase(role.getRoleName()) || RoleEnum.THERAPIST.name().equalsIgnoreCase(role.getRoleName())){
                roles.add(role);
            }else{
                throw new UserException("Role " + userRegistrationDTO.getRole().name() + " not allowed");
            }

            var userStatus = this.userStatusService.getUserStatus(UserStatusEnum.PENDING.name());

            if(sendPaymentRequest()){
                userStatus = this.userStatusService.getUserStatus(UserStatusEnum.ACTIVE.name());
            }

            final String encPwd = this.bCryptPasswordEncoder.encode(userRegistrationDTO.getPassword());
            userRegistrationDTO.setPassword(encPwd);

            var userCountry = this.countryService.getCountryByName(userRegistrationDTO.getCountry());

            var phones = buildPhones(userRegistrationDTO);

            Set<Document> documents = null;
            Set<Education> educations = null;

            if(RoleEnum.THERAPIST.name().equalsIgnoreCase(role.getRoleName())){
                log.info("Set therapist registration");
                documents = buildDocuments(userRegistrationDTO);
                educations = buildEducations(userRegistrationDTO);
            }

            var user = IEntityMapper.INSTANCE.
                    UserRegistrationDTOToEntity(userRegistrationDTO, roles, userStatus, language, userCountry, phones, documents, educations);

            this.userService.saveUser(user);

            buildRegistrationEmailNotification(userRegistrationDTO, UserStatusEnum.fromId(userStatus.getStatusName()));

            log.info("user saved. Generating token");

            // this section should be completed once they confirmed the email
            jwt = this.jwtService.generateToken(user, jwtExpirationTime, issuer);
            refreshJwt = this.jwtService.generateToken(user, jwtRefreshExpirationTime, issuer);

        }catch (NotFoundException ex){
            throw new UserException(ex.getMessage());
        }

        return AuthResponse.builder().accessToken(jwt).refreshToken(refreshJwt).build();
    }

    /** Method to validate therapist fields
     * @param userRegistrationDTO
     * @throws UserException
     */
    private void validateTherapistFields(UserRegistrationDTO userRegistrationDTO) throws UserException {

        if(RoleEnum.THERAPIST.equals(userRegistrationDTO.getRole())){
            log.info("Validate therapist fields");

            if(userRegistrationDTO.getDocuments().isEmpty()){
                throw new UserException("Therapist must provide at least one document");
            }

            if(userRegistrationDTO.getEducations().isEmpty()){
                throw new UserException("Therapist must provide at least one education");
            }
        }
    }

    /** Method to login a user
     * @param authRequest
     * @param issuer
     * @return
     * @throws UserException
     */
    public AuthResponse login(AuthRequest authRequest, String issuer) throws UserException {
        log.info("login request for user " + authRequest.getUsername());

        var user = this.userService.getUserByUsernameOrEmail(authRequest.getUsername());

        if(UserStatusEnum.LOCKED.name().equalsIgnoreCase(user.getStatus().getStatusName()) &&
            UserStatusEnum.BANNED.name().equalsIgnoreCase(user.getStatus().getStatusName())){
            log.info("user " + user.getUsername() +" account is locked or banned. The current status is " + user.getStatus().getStatusName());
            throw new UserException("user " + authRequest.getUsername() + " account is " + user.getStatus().getStatusName());
        }

        try{
            if(UserStatusEnum.INACTIVE.name().equalsIgnoreCase(user.getStatus().getStatusName())){
               user = this.userService.updateUserStatus(user.getUsername(), UserStatusEnum.ACTIVE.name());
            }
        }catch (NotFoundException ex){
            throw new UserException(ex.getMessage());
        }

        this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), authRequest.getPassword(), user.getAuthorities()));

        log.info("user " + authRequest.getUsername() +" found. Generating jwt token");
        final String jwt = this.jwtService.generateToken(user, jwtExpirationTime, issuer);
        final String refreshJwt = this.jwtService.generateToken(user, jwtRefreshExpirationTime, issuer);

        return AuthResponse.builder().accessToken(jwt).refreshToken(refreshJwt).build();
    }

    /** Method to request a password reset
     * @param email
     * @throws UserException
     */
    public void resetPasswordRequest(String email) throws UserException {
        log.info("email to send the token request " + email);

        try{
            var user = this.userService.getByEmail(email);
            validateBannedUser(user);
            log.info("Deleting previous tokens if any exists for user " + email);
            this.passwordResetTokenService.deleteToken(user);

            var passwordResetToken = this.passwordResetTokenService.savePasswordResetToken(user);

            buildUpdatePasswordEmailNotification(user, passwordResetToken.getToken());
            log.info("Email sent to " + email);

        }catch (NotFoundException ex){
            log.error(ex.getMessage() + ". No email will be sent");
        }
    }

    @Transactional
    public boolean changePassword(UpdPwdRequest updPwdRequest) throws UserException {
        log.debug("change password request received " + updPwdRequest.getToken());

        try{

            if(!updPwdRequest.getNewPassword().equals(updPwdRequest.getConfirmedPassword())){
                throw new UserException("new password does not match");
            }

            var passwordResetToken = this.passwordResetTokenService.getPasswordResetToken(updPwdRequest.getToken());

            if(Duration.between(LocalDateTime.now(), passwordResetToken.getExpiryDate()).toSeconds() > resetPasswordTokenTime){
                //delete token if expired
                this.passwordResetTokenService.deleteToken(passwordResetToken.getUser());
                throw new UserException("The token is not longer valid. Please create a new request");
            }

            var user = passwordResetToken.getUser();

            validateBannedUser(user);

            user.setPassword(this.bCryptPasswordEncoder.encode(updPwdRequest.getNewPassword()));
            var updUser = this.userService.updateUser(user);

            //delete used token
            this.passwordResetTokenService.deleteToken(updUser);

        }catch (NotFoundException ex){
            throw new UserException(ex.getMessage());
        }

        return true;
    }


    public AuthResponse refreshToken(String authorization) {
        log.info("refresh token request");
        String jwt = null;
        String refreshJwt = null;

        var user = getAuthenticatedUser(authorization);

        jwt = this.jwtService.generateToken(user, jwtExpirationTime);
        refreshJwt = this.jwtService.generateToken(user, jwtRefreshExpirationTime);

        return AuthResponse.builder().accessToken(jwt).refreshToken(refreshJwt).build();
    }

    /** Method to build the phones set from the DTO
     * @param userRegistrationDTO
     * @return
     * @throws NotFoundException
     */
    private Set<Phone> buildPhones(UserRegistrationDTO userRegistrationDTO) throws NotFoundException {
        Set<Phone> phones = new HashSet<>();
        for(var phone : userRegistrationDTO.getPhones()){
            var phoneCountry = this.countryService.getCountryByName(phone.getCountry());
            var phoneType = this.phoneTypeService.getPhoneType(phone.getPhoneType().name());
            var phoneNumber = phone.getPhoneNumber();
            phones.add(Phone.builder().country(phoneCountry).phoneType(phoneType).phone(phoneNumber).build());
        }
        return phones;
    }

    /** Method to build the documents set from the DTO
     * @param userRegistrationDTO
     * @return
     */
    private Set<Document> buildDocuments(UserRegistrationDTO userRegistrationDTO){
        Set<Document> documents = new HashSet<>();
        for(var document : userRegistrationDTO.getDocuments()){
            documents.add(Document.builder().location(document).build());
        }
        return documents;
    }

    /** Method to build the educations set from the DTO
     * @param userRegistrationDTO
     * @return
     * @throws NotFoundException
     */
    private Set<Education> buildEducations(UserRegistrationDTO userRegistrationDTO) throws NotFoundException {
        Set<Education> educations = new HashSet<>();
        for(var education : userRegistrationDTO.getEducations()){
            var degree = this.degreeService.getDegree(education.getDegree().name());
            educations.add(Education.builder().fieldOfStudy(education.getFieldOfStudy()).degree(degree).build());
        }
        return educations;
    }

    private User getAuthenticatedUser(String authorization) {
        String username;
        String token;
        User user;
        log.debug("validating token " + authorization);
        if (authorization != null && authorization.startsWith(BEARER)){
            token = authorization.substring(7);
            username = jwtService.extractUsername(token);

            log.debug("username extracted " + username);
            if(username != null && SecurityContextHolder.getContext().getAuthentication() != null){

                user = userService.getUserByUsernameOrEmail(username);
                if(!jwtService.isTokenValid(token,user)){
                    log.error("token expired. Please login again");
                    throw new JwtException("token expired. Please login again");
                }
                log.info("token valid. Returning user");
            }else{
                log.error("User " + username +  " is not authenticated to refresh the token");
                throw new JwtException("User " + username +  " is not authenticated to refresh the token");
            }
        }else{
            log.error("No token found");
            throw new JwtException("No token found");
        }
        return user;
    }

    /** Method to build the email notification once the user is registered
     * @param userRegistrationDTO
     * @param userStatusEnum
     */
    private void buildRegistrationEmailNotification(UserRegistrationDTO userRegistrationDTO, UserStatusEnum userStatusEnum) {

        var emailValues = new HashMap<EmailContentEnum, String>();
        emailValues.put(EmailContentEnum.NAME, userRegistrationDTO.getUsername());

        switch (userRegistrationDTO.getRole()){

            case USER:
                log.info("New USER registered: " + userRegistrationDTO.getUsername());

                var userEmailRequest = EmailRequestDTO.builder().
                        emailType(EmailTypeEnum.WELCOME_USER).
                        language(userRegistrationDTO.getLanguage()).
                        emails(Set.of(userRegistrationDTO.getEmail())).
                        values(emailValues).
                        build();
                this.emailService.sendEmail(userEmailRequest);

                break;
            case THERAPIST:
                log.info("New THERAPIST registered: " + userRegistrationDTO.getUsername());

                var emailType = UserStatusEnum.ACTIVE.equals(userStatusEnum.name()) ?
                        EmailTypeEnum.WELCOME_THERAPIST : EmailTypeEnum.PENDING_THERAPIST;

                var therapistRegisterRequest = EmailRequestDTO.builder().
                        emailType(emailType).
                        language(userRegistrationDTO.getLanguage()).
                        emails(Set.of(userRegistrationDTO.getEmail())).
                        values(emailValues).
                        build();

                this.emailService.sendEmail(therapistRegisterRequest);

                break;
        }
    }

    /** Method to build the email notification to update the password
     * @param user
     * @param token
     */
    private void buildUpdatePasswordEmailNotification(User user, String token) {

        var emailValues = new HashMap<EmailContentEnum, String>();
        var resetUrl = companyProperties.getResetPwdUrl().concat(token);

        emailValues.put(EmailContentEnum.NAME, user.getUsername());
        emailValues.put(EmailContentEnum.RESET, resetUrl);

        var updEmailRequest = EmailRequestDTO.builder().
                emailType(EmailTypeEnum.PASSWORD_UPDATE).
                language(LanguageEnum.fromId(user.getLanguage().getLanguageName())).
                emails(Set.of(user.getEmail())).
                values(emailValues).
                build();

        this.emailService.sendEmail(updEmailRequest);

    }

    private boolean sendPaymentRequest(){
        return true;
    }

    /** Method to validate if user is banned
     * @param user
     * @throws UserException
     */
    private void validateBannedUser(User user) throws UserException {
        if(UserStatusEnum.BANNED.name().equalsIgnoreCase(user.getStatus().getStatusName())){
            log.info("user " + user.getUsername() +" was banned permanently");
            throw new UserException("user " + user.getUsername() +" was banned permanently");
        }
    }

}
