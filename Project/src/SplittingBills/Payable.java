package SplittingBills;

public interface Payable{
    String CURRENCY = "PKR";          // public static final automatically
    float MAX_PAYMENT = 100000f;

    void payAmount(float amount) throws InvalidAmountException;
}