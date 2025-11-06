package com.psicovirtual.auth.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "PHONES")
public class Phone {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "phone_seq")
    @SequenceGenerator(name = "phone_seq", sequenceName = "phones_sequence", allocationSize = 1)
    private Long phoneId;
    @OneToOne
    @JoinColumn(name = "phone_type_id", nullable = false)
    private PhoneType phoneType;
    @OneToOne
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;
    private String phoneNumber;

}
