package SplittingBills;

public class Settlement implements Summarizable{
    private String payerName;
    private String recieverName;
    private float amount;

    Settlement(String payerName, String recieverName,float amount){
        this.payerName=payerName;
        this.recieverName=recieverName;
        this.amount=amount;
    }

    public String getPayerName(){
         return payerName; 
        }
    public String getRecieverName(){
        return recieverName; 
    }
    public float getAmount(){
         return amount; 
        }

    public void showSettlement(){
        System.out.println("payer name " + payerName);
        System.out.println("reciever name " + recieverName);
        System.out.println("amount:" + amount);
    }

    public void updateAmount(float newAmount){
        if(newAmount > 0){
            amount = newAmount;
            System.out.println("the updated amount for friend is " + amount);
        }
    }
        @Override
    public String getSummary(){
    return payerName + " owes " + recieverName + " " + Payable.CURRENCY + " " + String.format("%.2f", amount);    
    }

    @Override
    public void printSummary(){
        System.out.println("Summary: " + getSummary());
    }
}