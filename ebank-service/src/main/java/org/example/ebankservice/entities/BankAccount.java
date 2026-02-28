package org.example.ebankservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.*;
import org.example.ebankservice.modele.Customer;

import java.util.Date;
@Entity @Data @NoArgsConstructor
@AllArgsConstructor @Getter
@Setter@Builder
public class BankAccount {
    @Id
    private String Id;
    private Date createdAt;
    private double balance;
    private String type;
    private Long customerId;
    @Transient
    private Customer customer;
}
