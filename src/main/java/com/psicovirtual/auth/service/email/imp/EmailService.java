package com.psicovirtual.auth.service.email.imp;

import com.fasterxml.jackson.core.JsonProcessingException;

import com.psicovirtual.auth.component.EmailProperties;
import com.psicovirtual.auth.dto.email.EmailRequestDTO;
import com.psicovirtual.auth.service.email.IEmailOperations;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;


import static com.psicovirtual.auth.utils.ConversionUtils.parseObjectToJson;


@Service
@AllArgsConstructor
@Slf4j
public class EmailService implements IEmailOperations {

    private final EmailProperties emailProperties;
    private final WebClient.Builder webClientBuilder;


    @Override
    public void sendEmail(EmailRequestDTO emailRequestDTO) {

        try{
            log.info("Sending email with properties", emailRequestDTO.toString());
            sendHttpRequest(emailRequestDTO);
        }catch(JsonProcessingException ex){
            log.error("Error sending email: ", ex);
        }

    }

    /**
     * Method to send and httpRequest with the email details
     * @param emailRequestDTO
     */
    private void sendHttpRequest(EmailRequestDTO emailRequestDTO) throws JsonProcessingException {
        log.info("Creating web client to send email");
        log.info("url: " + emailProperties.getBaseUrl());

        final var webClient = webClientBuilder.baseUrl(emailProperties.getBaseUrl()).build();

        var json = parseObjectToJson(emailRequestDTO);

        webClient.post()
                .uri(emailProperties.getPath())
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(json))
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("Email sent successfully"))
                .doOnError(error -> log.error("Error sending email: ", error))
                .subscribe();;
    }

}
