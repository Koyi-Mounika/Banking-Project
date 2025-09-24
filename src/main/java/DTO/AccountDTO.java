package DTO;

import Entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class AccountDTO {
    private Long id;
    private Long accountNumber;
    private BigDecimal balance;
    private Role role; // Customer role

    // Constructor to create DTO from Account entity
    public AccountDTO(Long id, Long accountNumber, BigDecimal balance, Role role) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.role = role;


    }

}
