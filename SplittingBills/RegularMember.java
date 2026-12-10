package SplittingBills;


public class RegularMember extends Friends{

    RegularMember(String name, float amountpaid){
        super(name, amountpaid);
    }

    @Override
    public String getRole(){
        return "Regular Member";
    }
}