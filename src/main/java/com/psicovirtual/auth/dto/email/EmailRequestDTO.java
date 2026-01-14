package com.psicovirtual.auth.dto.email;

import com.psicovirtual.auth.utils.enums.EmailContentEnum;
import com.psicovirtual.auth.utils.enums.EmailTypeEnum;
import com.psicovirtual.auth.utils.enums.LanguageEnum;

import lombok.*;

import java.util.HashMap;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class EmailRequestDTO {

    private EmailTypeEnum emailType;
    private LanguageEnum language;
    private Set<String> emails;
    private HashMap<EmailContentEnum, String> values;

}
