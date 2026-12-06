package payment;

public class NagadPayment extends MobileWalletPayment {
    public NagadPayment(String walletNumber, String transactionId) {
        super(walletNumber, transactionId);
    }

    @Override
    public String getMethodName() {
        return "Nagad";
    }
}
