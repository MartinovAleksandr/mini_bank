package bank.domain;

public class DefaultAccountFactory implements AccountFactory {
    private static final double SAVINGS_MINIMUM = 1000;
    private static final double CREDIT_LIMIT = 50_000;

    @Override
    public BankAccount create(AccountType type, AccountNumber number, String owner, double initialBalance) {
        return switch (type) {
            case DEBIT -> new DebitAccount(number, owner, initialBalance);
            case SAVINGS -> new SavingsAccount(number, owner, initialBalance, SAVINGS_MINIMUM);
            case CREDIT -> new CreditAccount(number, owner, initialBalance, CREDIT_LIMIT);
        };
    }
}
