package SplittingBills;

import java.util.ArrayList;

public class Item implements Summarizable {
    private final String name;
    private final float price;
    private final ArrayList<String> sharedBy;

    Item(String name, float price, ArrayList<String> sharedBy){
        this.name = name;
        this.price = price;
        this.sharedBy = sharedBy;
    }

    public String getName(){
        return name;
    }

    public float getPrice(){
        return price;
    }

    public ArrayList<String> getSharedBy(){
        return sharedBy;
    }

    public float getSharePerPerson(){
        return price / sharedBy.size();
    }

    @Override
    public String getSummary(){
        return name + " - " + Payable.CURRENCY + " " + String.format("%.2f", price)
               + " (" + String.join(", ", sharedBy) + ")";
    }

    @Override
    public void printSummary(){
        System.out.println("Summary: " + getSummary());
    }
}