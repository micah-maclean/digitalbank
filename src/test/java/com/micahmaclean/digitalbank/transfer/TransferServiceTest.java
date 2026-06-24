package com.micahmaclean.digitalbank.transfer;

import com.micahmaclean.digitalbank.account.Account;
import com.micahmaclean.digitalbank.account.AccountService;
import com.micahmaclean.digitalbank.exception.AccountNotFoundException;
import com.micahmaclean.digitalbank.exception.InsufficientFundsException;
import com.micahmaclean.digitalbank.exception.SameAccountTransferException;
import com.micahmaclean.digitalbank.notification.TransferCompletedEvent;
import com.micahmaclean.digitalbank.transfer.dto.TransferRequest;
import com.micahmaclean.digitalbank.transfer.dto.TransferResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransferServiceTest {
    @Mock
    TransferRepository transferRepository;

    @Mock
    AccountService accountService;

    @Mock
    ApplicationEventPublisher eventPublisher;

    @InjectMocks
    TransferService transferService;

    @Test
    @DisplayName("should transfer fund when from account found")
    public void transfer_shouldTransferFunds_whenAccountsExist(){
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setBalance(BigDecimal.valueOf(1000));
        fromAccount.setName("Steve");

        Account toAccount = new Account();
        toAccount.setId(2L);
        toAccount.setBalance(BigDecimal.valueOf(2000));
        toAccount.setName("tony");

        Transfer savedTransfer = new Transfer();
        savedTransfer.setId(1L);
        savedTransfer.setFromAccountId(1L);
        savedTransfer.setToAccountId(2L);
        savedTransfer.setAmount(BigDecimal.valueOf(100));

        when(accountService.findEntityById(1L)).thenReturn(fromAccount);
        when(accountService.findEntityById(2L)).thenReturn(toAccount);
        when(transferRepository.save(any())).thenReturn(savedTransfer);

        // Act
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100));
        TransferResponse result = transferService.transfer(request);

        // Assert
        assertEquals(BigDecimal.valueOf(900), fromAccount.getBalance());
        assertEquals(BigDecimal.valueOf(2100), toAccount.getBalance());
        assertNotNull(result.id());
        verify(eventPublisher).publishEvent(new TransferCompletedEvent(1L, BigDecimal.valueOf(100)));
    }

    @Test
    @DisplayName("should throw exception when transferring to same account")
    public void transfer_shouldThrowException_whenSameAccount(){
        // Arrange
        TransferRequest request = new TransferRequest(1L, 1L, BigDecimal.valueOf(100));

        // Act and Assert
        assertThrows(SameAccountTransferException.class, () -> transferService.transfer(request));
    }

    @Test
    @DisplayName("should throw exception when from account not found")
    public void transfer_shouldThrowException_whenFromAccountNotFound(){
        // Arrange
        when(accountService.findEntityById(1L))
                .thenThrow(new AccountNotFoundException(1L));

        // Act
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100));

        // Assert
        assertThrows(AccountNotFoundException.class, () -> transferService.transfer(request));
    }

    @Test
    @DisplayName("should throw exception when to account not found")
    public void transfer_shouldThrowException_whenToAccountNotFound(){
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setBalance(BigDecimal.valueOf(1000));
        fromAccount.setName("Steve");

        when(accountService.findEntityById(1L)).thenReturn(fromAccount);
        when(accountService.findEntityById(2L))
                .thenThrow(new AccountNotFoundException(2L));

        // Act
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100));

        // Assert
        assertThrows(AccountNotFoundException.class, () -> transferService.transfer(request));
    }

    @Test
    @DisplayName("should throw exception when insufficient funds")
    public void transfer_shouldThrowException_whenInsufficientFunds(){
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setBalance(BigDecimal.valueOf(90));
        fromAccount.setName("Steve");

        Account toAccount = new Account();
        toAccount.setId(2L);
        toAccount.setBalance(BigDecimal.valueOf(2000));
        toAccount.setName("tony");

        when(accountService.findEntityById(1L)).thenReturn(fromAccount);
        when(accountService.findEntityById(2L)).thenReturn(toAccount);

        // Act and Assert
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(100));

        // Assert
        assertThrows(InsufficientFundsException.class, () -> transferService.transfer(request));
    }
}
