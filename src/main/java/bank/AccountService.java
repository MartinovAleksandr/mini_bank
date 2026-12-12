package bank;

import java.util.Optional;

public class AccountService {
    private final Repository<AccountNumber, BankAccount> accounts;

    public AccountService(Repository<AccountNumber, BankAccount> accounts) {
        this.accounts = accounts;
    }

    public void open(BankAccount account) {
        accounts.save(account);
    }

    public Optional<BankAccount> find(AccountNumber number) {
        if (!accounts.existsById(number)) {
            return Optional.empty();
        }
        return Optional.of(accounts.findById(number));
    }

    public boolean close(AccountNumber number) {
        return accounts.deleteById(number);
    }
}
