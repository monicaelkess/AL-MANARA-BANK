public enum CustomerTier {
    STANDARD(0.0, 0.000),
    SILVER(5.0, 0.005),
    GOLD(10.0, 0.010);

    private final double monthlyFee;
    private final double interestBonus;

    CustomerTier(double monthlyFee, double interestBonus) {
        this.monthlyFee = monthlyFee;
        this.interestBonus = interestBonus;
    }

    public double getMonthlyFee() {
        return monthlyFee;
    }

    public double getInterestBonus() {
        return interestBonus;
    }
}
