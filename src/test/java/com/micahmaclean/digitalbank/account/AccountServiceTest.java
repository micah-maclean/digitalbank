package com.micahmaclean.digitalbank.account;

import com.micahmaclean.digitalbank.account.dto.AccountResponse;
import com.micahmaclean.digitalbank.exception.AccountNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock AccountRepository accountRepository;
    @InjectMocks AccountService accountService;

    @Test
    @DisplayName("should return all accounts")
    void findAll_shouldReturnAllAccounts(){
        // Arrange
        Account account1 = new Account();
        account1.setId(1L);
        account1.setName("Steve");
        account1.setBalance(BigDecimal.valueOf(1000));

        Account account2 = new Account();
        account2.setId(2L);
        account2.setName("Tony");
        account2.setBalance(BigDecimal.valueOf(2000));

        when(accountRepository.findAll()).thenReturn(List.of(account1, account2));

        // Act
        List<AccountResponse> result = accountService.findAll();

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("should return account when id exists")
    void findById_shouldReturnAccount(){
        // Arrange
        Account account1 = new Account();
        account1.setId(1L);
        account1.setName("Steve");
        account1.setBalance(BigDecimal.valueOf(1000));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account1));

        // Act
        AccountResponse result = accountService.findById(1L);

        // Assert
        assertEquals("Steve", result.name());
    }

    @Test
    @DisplayName("should throw exception when account not found")
    void findById_shouldThrowException_whenAccountNotFound(){
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(AccountNotFoundException.class, () -> accountService.findById(99L));
    }

}
