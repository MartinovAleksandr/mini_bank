package bank.domain;

import java.util.Objects;

public abstract class BankAccount implements Identifiable<AccountNumber> {
    private final AccountNumber number;
    private final String owner;
    private double balance;

    protected BankAccount(AccountNumber number, String owner, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("РќР°С‡Р°Р»СЊРЅС‹Р№ Р±Р°Р»Р°РЅСЃ РЅРµ РјРѕР¶РµС‚ Р±С‹С‚СЊ РѕС‚СЂРёС†Р°С‚РµР»СЊРЅС‹Рј");
        }
        this.number = number;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public synchronized void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        increaseBalance(amount);
    }

    public abstract void withdraw(double amount);

    public synchronized double getBalance() { return balance; }
    public AccountNumber getNumber() { return number; }
    public String getOwner() { return owner; }

    @Override
    public AccountNumber getId() {
        return number;
    }

    // --- РњРµС‚РѕРґС‹, РґРѕСЃС‚СѓРїРЅС‹Рµ С‚РѕР»СЊРєРѕ РЅР°СЃР»РµРґРЅРёРєР°Рј (protected) ---

    /** РџСЂРѕРІРµСЂСЏРµС‚, С‡С‚Рѕ СЃСѓРјРјР° Р±РѕР»СЊС€Рµ РЅСѓР»СЏ */
    protected boolean isValidAmount(double amount) {
        return amount > 0;
    }

    /** РџСЂРѕРІРµСЂСЏРµС‚, С…РІР°С‚Р°РµС‚ Р»Рё СЃСЂРµРґСЃС‚РІ РґР»СЏ СЃРЅСЏС‚РёСЏ (РґР»СЏ РѕР±С‹С‡РЅРѕРіРѕ СЃС‡С‘С‚Р°) */
    protected synchronized boolean canWithdraw(double amount) {
        return isValidAmount(amount) && amount <= balance;
    }

    /** РР·РјРµРЅСЏРµС‚ Р±Р°Р»Р°РЅСЃ (РґРѕСЃС‚СѓРїРЅРѕ С‚РѕР»СЊРєРѕ РЅР°СЃР»РµРґРЅРёРєР°Рј) */
    protected synchronized void increaseBalance(double amount) {
        balance += amount;
    }

    /** РР·РјРµРЅСЏРµС‚ Р±Р°Р»Р°РЅСЃ (РґРѕСЃС‚СѓРїРЅРѕ С‚РѕР»СЊРєРѕ РЅР°СЃР»РµРґРЅРёРєР°Рј) */
    protected synchronized void decreaseBalance(double amount) {
        balance -= amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BankAccount other)) {
            return false;
        }
        return Objects.equals(number, other.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public synchronized String toString() {
        return getClass().getSimpleName()
                + "{number='" + number
                + "', owner='" + owner
                + "', balance=" + balance
                + "}";
    }
}
