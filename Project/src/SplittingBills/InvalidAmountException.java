package SplittingBills;

public class InvalidAmountException extends Exception{   // checked exception
    InvalidAmountException(String message){
        super(message);
    }
}

