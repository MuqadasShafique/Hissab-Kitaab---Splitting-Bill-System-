package SplittingBills;

import java.util.ArrayList;

public class Ledger<T extends Summarizable> {
    private final ArrayList<T> entries = new ArrayList<>();

    public void add(T item){
        entries.add(item);
    }

    public int size(){
        return entries.size();
    }

    public boolean isEmpty(){
        return entries.isEmpty();
    }

    public String toText(){
        StringBuilder sb = new StringBuilder();
        int number = 1;
        for(T item : entries){
            sb.append(number++).append(". ").append(item.getSummary()).append("\n");
        }
        return sb.toString();
    }
}
