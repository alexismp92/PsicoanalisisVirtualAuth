package com.psicovirtual.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.psicovirtual.auth.dao.PasswordResetTokenService;
import com.psicovirtual.auth.dto.auth.AuthRequest;
import com.psicovirtual.auth.dto.auth.UserDTO;
import com.psicovirtual.auth.dto.auth.ResetPwdRequest;
import com.psicovirtual.auth.dto.auth.UpdPwdRequest;
import com.psicovirtual.auth.entities.PasswordResetToken;
import com.psicovirtual.auth.utils.enums.LanguageEnum;
import com.psicovirtual.auth.utils.enums.RoleEnum;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ActiveProfiles("test")
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PasswordResetTokenService passwordResetTokenService;

    private PasswordResetToken passwordResetTokens;

    @BeforeEach
    void setUp() {
        this.passwordResetTokens = null;
    }

    @Test
    @Order(1)
    void register() throws Exception {

        var jsonRequest = """
                {
                  "username": "jhon_doe",
                  "password": "123456",
                  "role": "USER",
                  "language": "ENGLISH",
                  "name": "jhon",
                  "lastname": "doe",
                  "secondLastname": "",
                  "dob": "1992-03-15",
                  "country": "United States",
                  "phone": {
                    "phoneId": 0,
                    "phoneNumber": "1234567890",
                    "phoneCountry": {
                    "countryId": 0,
                    "countryName": "UNITED STATES",
                    "iso2": "US",
                    "countryCode": "+1"
                    }
                  },
                  "email": "jhon_doe@hotmail.com"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @Order(2)
    void login() throws Exception {
        var authRequest = AuthRequest.builder().username("jhon_doe").password("123456").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(3)
    void sendResetPasswordToken() throws Exception {

        var resetPwdRequest = ResetPwdRequest.builder().email("jhon_doe@hotmail.com").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPwdRequest)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    void resetPassword() throws Exception {
        this.passwordResetTokens = this.passwordResetTokenService.getPasswordResetToken(1L);

        var updPwdRequest = UpdPwdRequest.builder().
                token(this.passwordResetTokens.getToken()).newPassword("1234567").confirmedPassword("1234567").build();

        mockMvc.perform(MockMvcRequestBuilders
                        .patch("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updPwdRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void register_DuplicatedUsername() throws Exception {

        var jsonRequest = """
                {
                  "username": "jhon_doe",
                  "password": "123456",
                  "role": "USER",
                  "language": "ENGLISH",
                  "name": "jhon",
                  "lastname": "doe",
                  "secondLastname": "",
                  "dob": "1992-03-15",
                  "country": "United States",
                  "phone": {
                    "phoneId": 0,
                    "phoneNumber": "1234567890",
                    "phoneCountry": {
                    "countryId": 0,
                    "countryName": "UNITED STATES",
                    "iso2": "US",
                    "countryCode": "+1"
                    }
                  },
                  "email": "jhon_doe@hotmail.com"
                }
                """;

        //var registerRequest = UserDTO.builder()
        //        .username("testingUser").password("123456").email("test_new@gmail.com").role(RoleEnum.USER).build();

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_DuplicatedEmail() throws Exception {

        var jsonRequest = """
                {
                  "username": "jane_doe",
                  "password": "123456",
                  "role": "USER",
                  "language": "ENGLISH",
                  "name": "jane",
                  "lastname": "doe",
                  "secondLastname": "",
                  "dob": "1992-03-15",
                  "country": "United States",
                  "phone": {
                    "phoneId": 0,
                    "phoneNumber": "1234567890",
                    "phoneCountry": {
                    "countryId": 0,
                    "countryName": "UNITED STATES",
                    "iso2": "US",
                    "countryCode": "+1"
                    }
                  },
                  "email": "jhon_doe@hotmail.com"
                }
                """;

        //var registerRequest = UserDTO.builder()
        //        .username("newTestingUser").password("fjdsn82yuh").email("test@gmail.com").role(RoleEnum.USER).build();

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_invalidUser() throws Exception {
        var authRequest = AuthRequest.builder().username("adhadoijsda").password("123456").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_invalidPassword() throws Exception {
        var authRequest = AuthRequest.builder().username("jhon_doe").password("cnjdslkjsda").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendResetPasswordToken_NonExistentEmail() throws Exception {

        var resetPwdRequest = ResetPwdRequest.builder().email("testsalj@sajsak.com").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPwdRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void sendResetPasswordToken_MalformedEmail() throws Exception {

        var resetPwdRequest = ResetPwdRequest.builder().email("testsaljsajsak.com").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPwdRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resetPassword_InvalidToken() throws Exception {

        var updPwdRequest = UpdPwdRequest.builder().
                token("saynd8a7tf67wt74y2bhjjsaa").newPassword("1234567").confirmedPassword("1234567").build();

        mockMvc.perform(MockMvcRequestBuilders
                        .patch("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updPwdRequest)))
                .andExpect(status().isBadRequest());
    }

}