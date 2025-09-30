package com.psicovirtual.auth.component;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Data
@Component
@ConfigurationProperties(prefix = "email.cfg")
public class EmailProperties {
    private String baseUrl;
    private String path;
}
