package bank.domain;

public final class ProgressiveCommissionPolicy implements CommissionPolicy {
    private static final double FREE_TIER = 100_000;
    private static final double MIDDLE_TIER = 400_000;
    private static final double MIDDLE_RATE = 0.01;
    private static final double TOP_RATE = 0.015;

    @Override
    public double calculate(double amount) {
        if (amount <= FREE_TIER) {
            return 0;
        }
        double remaining = amount - FREE_TIER;
        double commission = 0;
        double middle = Math.min(remaining, MIDDLE_TIER);
        commission += middle * MIDDLE_RATE;
        remaining -= middle;
        commission += remaining * TOP_RATE;
        return commission;
    }
}
