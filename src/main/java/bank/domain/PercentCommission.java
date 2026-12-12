package bank.domain;

public class PercentCommission implements CommissionPolicy {
    private final double percent;

    public PercentCommission(double percent) {
        if (percent < 0) {
            throw new IllegalArgumentException("РџСЂРѕС†РµРЅС‚ РЅРµ РјРѕР¶РµС‚ Р±С‹С‚СЊ РѕС‚СЂРёС†Р°С‚РµР»СЊРЅС‹Рј");
        }
        this.percent = percent;
    }

    @Override
    public double calculate(double amount) {
        return amount * (percent / 100.0);
    }
}