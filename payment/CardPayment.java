package payment;

public class CardPayment implements PaymentMethod {
    private String cardNumber;
    private String cardHolder;
    private String expiryDate;
    private String cvv;

    public CardPayment(String cardNumber, String cardHolder, String expiryDate, String cvv) {
        this.cardNumber = cardNumber != null ? cardNumber.replaceAll("\\s+", "") : "";
        this.cardHolder = cardHolder != null ? cardHolder.trim() : "";
        this.expiryDate = expiryDate != null ? expiryDate.trim() : "";
        this.cvv = cvv != null ? cvv.trim() : "";
    }

    @Override
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        if (cardNumber.length() < 13 || cardNumber.length() > 19) return false;
        if (!cardNumber.matches("\\d+")) return false;
        if (cardHolder.isEmpty()) return false;
        if (!expiryDate.matches("(0[1-9]|1[0-2])/(\\d{2}|\\d{4})")) return false;
        if (cvv.length() < 3 || cvv.length() > 4 || !cvv.matches("\\d+")) return false;

        return true;
    }

    @Override
    public String getMethodName() {
        return "Credit/Debit Card";
    }

    @Override
    public String getPaymentDetails() {
        String maskedNumber = cardNumber.length() >= 4 ? "**** **** **** " + cardNumber.substring(cardNumber.length() - 4) : "****";
        return "Card [" + maskedNumber + "] - Holder: " + cardHolder + " (Exp: " + expiryDate + ")";
    }
}
