package SplittingBills;

public class GroupLeader extends Friends {
    String label="Group Leader";             // it will be the same name as parent variable
    private int groupSize;

    GroupLeader(String name, float amountpaid, int groupSize){
        super(name,amountpaid);               
        this.groupSize=groupSize;
    }

    @Override
    public String getRole(){
        return super.getRole()+ " and Leader";  //its parent method
    }

    @Override
    public void displayInfo() {
        super.displayInfo();                   //its  parent method
        System.out.println(" Parent label: " + super.label);   //its  parent variable...thats why super
        System.out.println("My label   : " + label);
        System.out.println(" Group size: " + groupSize);
    }
}