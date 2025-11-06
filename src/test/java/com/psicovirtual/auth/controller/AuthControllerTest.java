package com.psicovirtual.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.psicovirtual.auth.dao.PasswordResetTokenService;
import com.psicovirtual.auth.dto.auth.AuthRequest;
import com.psicovirtual.auth.dto.auth.ResetPwdRequest;
import com.psicovirtual.auth.dto.auth.UpdPwdRequest;
import com.psicovirtual.auth.entities.PasswordResetToken;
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
    void registerTest() throws Exception {

        var jsonRequest = """
                {
                  "username": "jhon_doe",
                  "password": "123456",
                  "role": "THERAPIST",
                  "language": "ENGLISH",
                  "name": "jhon",
                  "lastname": "doe",
                  "secondLastname": "",
                  "dob": "1992-03-15",
                  "country": "United States",
                  "phones": [
                        {
                          "phoneType": "MOBILE",
                          "country": "United States",
                          "phoneNumber": "1234567890"
                        }
                      ],
                      "documents": [
                        "/documents/img_94079318023.jpg"
                      ],
                      "educations": [
                        {
                          "degree" : "MASTER",
                          "fieldOfStudy" : "Psychology"
                        }
                      ],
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
    void loginTest() throws Exception {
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
    void sendResetPasswordTokenTest() throws Exception {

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
    void resetPasswordTest() throws Exception {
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
    void registerDuplicatedUsernameTest() throws Exception {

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
                  "phones": [
                       {
                         "phoneType": "MOBILE",
                         "country": "United States",
                         "phoneNumber": "1234567890"
                       }
                     ],
                  "email": "jhon_doe@hotmail.com"
                }
                """;


        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerDuplicatedEmailTest() throws Exception {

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
                  "phones": [
                       {
                         "phoneType": "MOBILE",
                         "country": "United States",
                         "phoneNumber": "1234567890"
                       }
                     ],
                  "email": "jhon_doe@hotmail.com"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginInvalidUserTest() throws Exception {
        var authRequest = AuthRequest.builder().username("adhadoijsda").password("123456").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginInvalidPasswordTest() throws Exception {
        var authRequest = AuthRequest.builder().username("jhon_doe").password("cnjdslkjsda").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sendResetPasswordTokenNonExistentEmailTest() throws Exception {

        var resetPwdRequest = ResetPwdRequest.builder().email("testsalj@sajsak.com").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPwdRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void sendResetPasswordTokenMalformedEmailTest() throws Exception {

        var resetPwdRequest = ResetPwdRequest.builder().email("testsaljsajsak.com").build();
        mockMvc.perform(MockMvcRequestBuilders
                        .post("/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetPwdRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resetPasswordInvalidTokenTest() throws Exception {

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