package bank.domain;

public final class VipCommissionPolicy implements CommissionPolicy {
    private static final double RATE = 0.002;

    @Override
    public double calculate(double amount) {
        return amount * RATE;
    }
}
