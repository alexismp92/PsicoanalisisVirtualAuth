package com.psicovirtual.auth.component;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "company.cfg")
public class CompanyProperties {
    private String baseUrl;
    private String resetPwdUrl;
}
