package bank.application;

import bank.domain.*;
import bank.ports.*;

import java.util.Optional;

public class AccountService {
    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public void open(BankAccount account) {
        accounts.save(account);
    }

    public Optional<BankAccount> find(AccountNumber number) {
        return accounts.findById(number);
    }

    public boolean close(AccountNumber number) {
        return accounts.deleteById(number);
    }
}
