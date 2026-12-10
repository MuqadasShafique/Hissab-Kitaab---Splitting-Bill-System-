package SplittingBills;

public class DinnerBill extends Bills{

    DinnerBill(String billName, float totalAmount, Friends paidBY){
        super(billName,totalAmount,paidBY);
    }

    @Override
    public String billType(){
         return "Dinner"; 
        }
    @Override
    public float calculateShare(int No_Of_Friends, float discountPercent){
        float normal=super.calculateShare(No_Of_Friends, discountPercent);
        return normal+normal*0.10f;
    }

    @Override
    public float calculateShare(int No_Of_Friends){
        float normal=super.calculateShare(No_Of_Friends);   //parent 
        return normal+normal*0.10f;                       //add 10% service charges 
    }
}
