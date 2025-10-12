package com.psicovirtual.auth.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "PHONE_TYPES")
public class PhoneType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "phone_type_seq")
    @SequenceGenerator(name = "phone_type_seq", sequenceName = "phone_types_sequence", allocationSize = 1)
    private Long phoneTypeId;
    private String phoneType;
}
