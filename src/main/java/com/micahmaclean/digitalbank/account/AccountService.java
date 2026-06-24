package com.micahmaclean.digitalbank.account;

import com.micahmaclean.digitalbank.account.dto.AccountResponse;
import com.micahmaclean.digitalbank.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<AccountResponse> findAll(){
        return accountRepository.findAll()
                .stream()
                .map(account -> new AccountResponse(
                        account.getId(),
                        account.getName(),
                        account.getBalance()
                ))
                .toList();
    }

    public AccountResponse findById(Long id) {
        Account account = findEntityById(id);
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getBalance()
        );
    }

    // Internal use only - not exposed via controller
    public Account findEntityById(Long id){
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    public void update(Account account){
        accountRepository.save(account);
    }
}
