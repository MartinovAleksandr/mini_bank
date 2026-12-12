package bank.adapters;

import bank.domain.*;
import bank.ports.*;

import java.util.List;
import java.util.Optional;

public class RepositoryAccountAdapter implements AccountRepository {
    private final Repository<AccountNumber, BankAccount> delegate;

    public RepositoryAccountAdapter(Repository<AccountNumber, BankAccount> delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<BankAccount> findById(AccountNumber number) {
        if (!delegate.existsById(number)) {
            return Optional.empty();
        }
        return Optional.of(delegate.findById(number));
    }

    @Override
    public void save(BankAccount account) {
        delegate.save(account);
    }

    @Override
    public boolean deleteById(AccountNumber number) {
        return delegate.deleteById(number);
    }

    @Override
    public List<BankAccount> findAll() {
        return delegate.findAll();
    }
}
