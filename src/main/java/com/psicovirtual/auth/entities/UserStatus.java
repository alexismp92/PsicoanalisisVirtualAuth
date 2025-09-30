package com.psicovirtual.auth.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class UserStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_status_seq")
    @SequenceGenerator(name = "user_status_seq", sequenceName = "user_status_sequence", allocationSize = 1)
    private Long statusId;
    private String statusName;

}
