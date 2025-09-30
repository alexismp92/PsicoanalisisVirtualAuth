package com.psicovirtual.auth.service.email;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.psicovirtual.auth.dto.email.EmailRequestDTO;

public interface IEmailOperations {


    /** * Method to send an email to the recipient
     * @param emailRequestDTO
     * @throws JsonProcessingException
     */
    void sendEmail(EmailRequestDTO emailRequestDTO) throws JsonProcessingException;
}
