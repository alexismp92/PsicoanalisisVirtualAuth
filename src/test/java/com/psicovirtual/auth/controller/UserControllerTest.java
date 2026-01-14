package com.psicovirtual.auth.controller;

import com.psicovirtual.auth.service.JwtService;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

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
                        .post("/auth/register").secure(true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    void getAllTherapistsTest() throws Exception {
        mockMvc.perform(get("/users").secure(true)
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void getUserAuthenticatedTest() throws Exception {
        long userId = 1L;
        mockMvc.perform(get("/users/{id}", userId).secure(true)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void getUserUnauthorizedTest() throws Exception {
        long userId = 1L;
        mockMvc.perform(get("/users/{id}", userId).secure(true)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "jhondoe")
    void updateUserAuthorizedTest() throws Exception {
        long userId = 1L;

        var jsonRequest = """
                {
                    "userId": 1,
                    "username": "jhondoe",
                    "password": "$2a$10$nqHsSEHgS0umtYuth9gIyeZyzVC1NqKf3Ir5UiALtKlhh5ptBwsDy",
                    "roles": [
                      {
                        "roleId": 2,
                        "roleName": "THERAPIST"
                      }
                    ],
                    "status": {
                      "statusId": 1,
                      "statusName": "ACTIVE"
                    },
                    "language": {
                      "languageId": 1,
                      "languageCode": "EN",
                      "languageName": "ENGLISH"
                    },
                    "name": "Jhon",
                    "middleName": null,
                    "lastname": "Doe",
                    "secondLastname": "Doe",
                    "dob": "1992-04-01",
                    "registrationDate": "2025-11-05T00:00:00",
                    "updatedDate": "2025-11-05T00:00:00",
                    "country": {
                      "countryId": 141,
                      "countryName": "Mexico",
                      "iso2": "MX",
                      "iso3": "MEX",
                      "numericCode": "484",
                      "phoneCode": "52",
                      "currency": "MXN",
                      "emoji": "🇲🇽"
                    },
                    "phones": [
                      {
                        "phoneId": 4,
                        "phoneType": {
                          "phoneTypeId": 1,
                          "phoneType": "MOBILE"
                        },
                        "country": {
                          "countryId": 141,
                          "countryName": "Mexico",
                          "iso2": "MX",
                          "iso3": "MEX",
                          "numericCode": "484",
                          "phoneCode": "52",
                          "currency": "MXN",
                          "emoji": "🇲🇽"
                        },
                        "phoneNumber": "5512345678"
                      }
                    ],
                    "documents": [
                      {
                        "documentId": 1,
                        "location": "/docs/document1.jpg"
                      }
                    ],
                    "educations": [
                      {
                        "educationId": 1,
                        "fieldOfStudy": "Psychology",
                        "degree": {
                          "degreeId": 3,
                          "degreeName": "BACHELOR"
                        }
                      }
                    ],
                    "email": "jhondoe@hotmail.com"
                  }
                """;

        when(jwtService.getCurrentUserId()).thenReturn(userId);

        mockMvc.perform(put("/users/{id}", userId).secure(true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "jhondoe")
    void updateUserDocumentsTest() throws Exception {
        long userId = 1L;

        var jsonRequest = """
            [
                "/docs/document2.jpg"
            ]        
            """;

        when(jwtService.getCurrentUserId()).thenReturn(userId);

        mockMvc.perform(patch("/users/{id}/documents", userId).secure(true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "janedoe")
    void updateUserUnauthorizedTest() throws Exception {
        long userId = 1L;
        long otherUserId = 2L;

        var jsonRequest = """
                {
                    "userId": 1,
                    "username": "jhondoe",
                    "password": "$2a$10$nqHsSEHgS0umtYuth9gIyeZyzVC1NqKf3Ir5UiALtKlhh5ptBwsDy",
                    "roles": [
                      {
                        "roleId": 2,
                        "roleName": "THERAPIST"
                      }
                    ],
                    "status": {
                      "statusId": 1,
                      "statusName": "ACTIVE"
                    },
                    "language": {
                      "languageId": 1,
                      "languageCode": "EN",
                      "languageName": "ENGLISH"
                    },
                    "name": "Jhon",
                    "middleName": null,
                    "lastname": "Doe",
                    "secondLastname": "Doe",
                    "dob": "1992-04-01",
                    "registrationDate": "2025-11-05T00:00:00",
                    "updatedDate": "2025-11-05T00:00:00",
                    "country": {
                      "countryId": 141,
                      "countryName": "Mexico",
                      "iso2": "MX",
                      "iso3": "MEX",
                      "numericCode": "484",
                      "phoneCode": "52",
                      "currency": "MXN",
                      "emoji": "🇲🇽"
                    },
                    "phones": [
                      {
                        "phoneId": 4,
                        "phoneType": {
                          "phoneTypeId": 1,
                          "phoneType": "MOBILE"
                        },
                        "country": {
                          "countryId": 141,
                          "countryName": "Mexico",
                          "iso2": "MX",
                          "iso3": "MEX",
                          "numericCode": "484",
                          "phoneCode": "52",
                          "currency": "MXN",
                          "emoji": "🇲🇽"
                        },
                        "phoneNumber": "5512345678"
                      }
                    ],
                    "documents": [
                      {
                        "documentId": 1,
                        "location": "/docs/document1.jpg"
                      }
                    ],
                    "educations": [
                      {
                        "educationId": 1,
                        "fieldOfStudy": "Psychology",
                        "degree": {
                          "degreeId": 3,
                          "degreeName": "BACHELOR"
                        }
                      }
                    ],
                    "email": "jhondoe@hotmail.com"
                  }
                """;

        when(jwtService.getCurrentUserId()).thenReturn(otherUserId);

        mockMvc.perform(put("/users/{id}", userId).secure(true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isForbidden());
    }
}