package payment;

public class CashOnDelivery implements PaymentMethod {
    private String deliveryAddress;
    private String contactPhone;

    public CashOnDelivery(String deliveryAddress, String contactPhone) {
        this.deliveryAddress = deliveryAddress;
        this.contactPhone = contactPhone;
    }

    @Override
    public boolean processPayment(double amount) {
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            return false;
        }
        if (contactPhone == null || contactPhone.trim().length() < 7) {
            return false;
        }
        return amount > 0;
    }

    @Override
    public String getMethodName() {
        return "Cash on Delivery (COD)";
    }

    @Override
    public String getPaymentDetails() {
        return "Cash payable upon delivery to: " + deliveryAddress + " (Phone: " + contactPhone + ")";
    }
}
