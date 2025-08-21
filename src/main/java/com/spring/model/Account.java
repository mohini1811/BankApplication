package com.spring.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity

public class Account {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotNull
        private String accountHolderFirstName;

        @NotNull
        private String accountHolderLastName;

        @Column(unique = true, nullable = false)
        private String accountNo;

        @Enumerated(EnumType.STRING)
        @NotNull
        private AccountType accountType;

        @NotNull
        private boolean kycCompleted;

        @NotNull
        private String nationality;

        @Enumerated(EnumType.STRING)
        private AccountStatus status = AccountStatus.ACTIVE;

        @NotNull
        private String address;

        @NotNull
        private double balance;

}

