package SplittingBills;

public abstract class Bills{
    private String billName;
    private float totalAmount;
    private Friends paidBY;

    Bills(String billName, float totalAmount, Friends paidBY){
        this.billName=billName;
        this.totalAmount=totalAmount;
        this.paidBY=paidBY;
    }

    public String getBillName(){ //getter setter ...billname , totalamount, and paidBY ..is private ..so we use getter setter 
        return billName; 
    }
    public float getTotalAmount(){
        return totalAmount; 
    }
    public void setTotalAmount(float totalAmount){
        if(totalAmount > 0){
            this.totalAmount=totalAmount;
        }
    }
    public Friends getPaidBY(){
         return paidBY; 
        }
    public abstract String billType();//its abstract method 

    //overloading
    public float calculateShare(int No_Of_Friends) {
        if(No_Of_Friends <= 0){
            throw new IllegalArgumentException("Number of friends must be greater than 0");
        }
        return totalAmount / No_Of_Friends;
    }
        public float calculateShare(int No_Of_Friends, float discountPercent) {
        if(No_Of_Friends <= 0){
            throw new IllegalArgumentException("Number of friends must be greater than 0");
        }
        float discounted=totalAmount-(totalAmount* discountPercent /100);
        return discounted / No_Of_Friends;
    }

    public Settlement createSettlement(Friends owingFriend, int No_Of_Friends){
        float share=calculateShare(No_Of_Friends);//here late binding is happining
        return new Settlement(owingFriend.getName(), paidBY.getName(), share);
    }

    public final void displayBills(){         // final..children cant override
        System.out.println("bill type " + billType());
        System.out.println("bill name " + billName);
        System.out.println("total amount " + totalAmount);
        System.out.println("paid by " + paidBY.getName());
    }

    // nested class ..inner
    class Receipt{
        void print(){
            System.out.println("Recipt");
            System.out.println(billType() + ":" + billName + "=" + totalAmount);
            System.out.println("Paid by : " + paidBY.getName());
        }
    }

    public void printReceipt(){
        Receipt r = new Receipt();
        r.print();
    }
}