package com.psicovirtual.auth.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Entity
@Table(name = "COUNTRIES")
public class Country {
    @Id
    private long countryId;
    @Column(nullable = false)
    private String countryName;
    @Column(nullable = false, length = 2)
    private String iso2;
    @Column(length = 3)
    private String iso3;
    @Column(length = 3)
    private String numericCode;
    @Column(length = 10)
    private String phoneCode;
    @Column(length = 10)
    private String currency;
    private String emoji;

}
