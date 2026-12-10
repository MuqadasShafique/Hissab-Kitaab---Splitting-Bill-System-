package SplittingBills;

public class Friends extends Person implements Payable, Reportable, Summarizable{
    private float amountpaid;
    protected String label ="Friend";

    Friends(String name, float amountpaid){
        super(name);                           // name is from parent constructor
        this.amountpaid=amountpaid;
    }

    public String getName(){
         return name; 
        }
    public void setName(String name){
        if (name!= null && !name.isEmpty()){
            this.name=name;
        }
    }

    public float getAmountpaid(){
         return amountpaid; 
        }
    public void setAmountpaid(float amountpaid){
        if(amountpaid>= 0){
        this.amountpaid=amountpaid;
        }
    }

    @Override
    public String getRole(){
        return "Friend"; 
    }

    public void displayInfo(){
        System.out.println("name of a person who paid: " + name);
        System.out.println("amount paid: " + amountpaid);
    }

        @Override
    public void payAmount(float amount) throws InvalidAmountException{
        if(amount <= 0){
            throw new InvalidAmountException("Amount must be greater than 0");
        }
        if(amount > MAX_PAYMENT){
            throw new InvalidAmountException("Amount is more than " + MAX_PAYMENT + " " + CURRENCY);
        }
        amountpaid = amountpaid + amount;
        System.out.println(" the total amount for: " + name + " is " + amountpaid + " " + CURRENCY);
    }

    @Override
    public void report() {
        System.out.println("Report: " + name + " (" + getRole() + ") has paid " + amountpaid);
    }
        @Override
    public String getSummary(){
        return name + " (" + getRole() + ") paid " + CURRENCY + " " + String.format("%.2f", amountpaid);    }

    @Override
    public void printSummary(){
        System.out.println("Summary: " + getSummary());
    }
}

