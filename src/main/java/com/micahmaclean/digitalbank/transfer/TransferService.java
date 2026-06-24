package com.micahmaclean.digitalbank.transfer;

import com.micahmaclean.digitalbank.account.Account;
import com.micahmaclean.digitalbank.account.AccountService;
import com.micahmaclean.digitalbank.exception.InsufficientFundsException;
import com.micahmaclean.digitalbank.exception.SameAccountTransferException;
import com.micahmaclean.digitalbank.notification.TransferCompletedEvent;
import com.micahmaclean.digitalbank.transfer.dto.TransferRequest;
import com.micahmaclean.digitalbank.transfer.dto.TransferResponse;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountService accountService;
    private final ApplicationEventPublisher eventPublisher;

    public TransferService(TransferRepository transferRepository, AccountService accountService, ApplicationEventPublisher eventPublisher) {
        this.transferRepository = transferRepository;
        this.accountService = accountService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest transferRequest){
        if (transferRequest.fromAccountId().equals(transferRequest.toAccountId())) {
            throw new SameAccountTransferException();
        }

        // Load accounts in consistent ID order to prevent deadlocks in concurrent transfers
        Long firstId = Math.min(transferRequest.fromAccountId(), transferRequest.toAccountId());
        Long secondId = Math.max(transferRequest.fromAccountId(), transferRequest.toAccountId());

        Account first = accountService.findEntityById(firstId);
        Account second = accountService.findEntityById(secondId);

        Account fromAccount = first.getId().equals(transferRequest.fromAccountId()) ? first : second;
        Account toAccount = first.getId().equals(transferRequest.toAccountId()) ? first : second;

        if(fromAccount.getBalance().compareTo(transferRequest.amount()) < 0){
            throw new InsufficientFundsException();
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(transferRequest.amount()));
        toAccount.setBalance(toAccount.getBalance().add(transferRequest.amount()));

        accountService.update(fromAccount);
        accountService.update(toAccount);

        Transfer transfer = new Transfer();
        transfer.setAmount(transferRequest.amount());
        transfer.setFromAccountId(transferRequest.fromAccountId());
        transfer.setToAccountId(transferRequest.toAccountId());

        Transfer savedTransfer = transferRepository.save(transfer);

        eventPublisher.publishEvent(new TransferCompletedEvent(transferRequest.fromAccountId(), transferRequest.amount()));

        return new TransferResponse(
                savedTransfer.getId(),
                savedTransfer.getFromAccountId(),
                savedTransfer.getToAccountId(),
                savedTransfer.getAmount(),
                savedTransfer.getCreatedAt());
    }
}
