package SplittingBills;

public abstract class Person{
    protected String name;

    Person(String name){
        this.name=name;
    }

    public abstract String getRole();  //no body..because its abstract

    public void showName(){               //it has body..becuse its normal method
        System.out.println("Name: " + name);
    }
}