package payment;

public class BkashPayment extends MobileWalletPayment {
    public BkashPayment(String walletNumber, String transactionId) {
        super(walletNumber, transactionId);
    }

    @Override
    public String getMethodName() {
        return "bKash";
    }
}
