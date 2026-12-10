package SplittingBills;


public class LunchBill extends Bills{
    LunchBill(String billName,float totalAmount,Friends paidBY){
        super(billName, totalAmount, paidBY);
    }
    @Override
    public String billType(){
         return "Lunch"; 

    }
}