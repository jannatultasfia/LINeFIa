package payment;

public abstract class MobileWalletPayment implements PaymentMethod {
    protected final String walletNumber;
    protected final String transactionId;

    protected MobileWalletPayment(String walletNumber, String transactionId) {
        this.walletNumber = walletNumber != null ? walletNumber.replaceAll("[\\s-]", "") : "";
        this.transactionId = transactionId != null ? transactionId.trim().toUpperCase() : "";
    }

    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;

        String number = walletNumber.replaceFirst("^(\\+?88)", "");
        if (!number.matches("01[3-9]\\d{8}")) return false;

        return transactionId.matches("[A-Z0-9]{8,12}");
    }

    @Override
    public String getPaymentDetails() {
        String masked = walletNumber.length() >= 4
                ? "*******" + walletNumber.substring(walletNumber.length() - 4)
                : "****";
        return getMethodName() + " [" + masked + "] - TrxID: " + transactionId;
    }
}
