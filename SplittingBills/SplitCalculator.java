package SplittingBills;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SplitCalculator {
    private static final float EPS = 0.005f;

    private final HashMap<String, Float> netBalances = new HashMap<>();
    private Ledger<Settlement> ledger = new Ledger<>();
    private float share;
    private float effectiveTotal;
    private final HashMap<String, Float> owed = new HashMap<>();
    private float tip = 0;

    public void calculate(Bills bill, ArrayList<Friends> friends, float discountPercent)
            throws InvalidAmountException {

        if(friends.size() < 2){
            throw new InvalidAmountException("Add at least 2 friends to split a bill");
        }

        netBalances.clear();
        ledger = new Ledger<>();

        int count = friends.size();
        share = bill.calculateShare(count, discountPercent);
        share = share + share * tip / 100;
        effectiveTotal = share * count;

        float totalPaid = 0;
        for(Friends f : friends){
            totalPaid += f.getAmountpaid();
        }
        if(Math.abs(totalPaid - effectiveTotal) > 0.05f){
            throw new InvalidAmountException(String.format(
                "Total paid (%.2f) must equal the bill total (%.2f). Difference: %.2f",
                totalPaid, effectiveTotal, effectiveTotal - totalPaid));
        }

        for(Friends f : friends){
            netBalances.put(f.getName(), f.getAmountpaid() - share);   // autoboxing
        }

                settle();
    }

        private void settle(){
        HashMap<String, Float> work = new HashMap<>(netBalances);
        while(true){
            String creditor = null;
            String debtor = null;
            for(Map.Entry<String, Float> e : work.entrySet()){
                float v = e.getValue();
                if(v > EPS && (creditor == null || v > work.get(creditor))){
                    creditor = e.getKey();
                }
                if(v < -EPS && (debtor == null || v < work.get(debtor))){
                    debtor = e.getKey();
                }
            }
            if(creditor == null || debtor == null){
                break;
            }
            float amount = Math.min(work.get(creditor), -work.get(debtor));
            ledger.add(new Settlement(debtor, creditor, amount));
            work.put(creditor, work.get(creditor) - amount);
            work.put(debtor, work.get(debtor) + amount);
        }
    }

    public void calculateItemized(Bills bill, ArrayList<Friends> friends, ArrayList<Item> items,
                                  float discountPercent) throws InvalidAmountException {
        if(friends.size() < 2){
            throw new InvalidAmountException("Add at least 2 friends to split a bill");
        }
        netBalances.clear();
        owed.clear();
        ledger = new Ledger<>();

        // one factor for everyone: discount, Dinner service charge (polymorphism), and tip
        float factor = bill.calculateShare(1, discountPercent) / bill.getTotalAmount();
        factor = factor * (1 + tip / 100);

        for(Friends f : friends){
            owed.put(f.getName(), 0f);
        }
        for(Item it : items){
            for(String who : it.getSharedBy()){
                owed.put(who, owed.get(who) + it.getSharePerPerson());
            }
        }

        effectiveTotal = 0;
        float totalPaid = 0;
        for(Friends f : friends){
            float amount = owed.get(f.getName()) * factor;
            owed.put(f.getName(), amount);
            effectiveTotal += amount;
            totalPaid += f.getAmountpaid();
        }
        share = effectiveTotal / friends.size();

        if(Math.abs(totalPaid - effectiveTotal) > 0.05f){
            throw new InvalidAmountException(String.format(
                "Total paid (%.2f) must equal the bill total (%.2f). Difference: %.2f",
                totalPaid, effectiveTotal, effectiveTotal - totalPaid));
        }

        for(Friends f : friends){
            netBalances.put(f.getName(), f.getAmountpaid() - owed.get(f.getName()));
        }
        settle();
    }

    public void setTip(float tip){
        this.tip = tip;
    }

    public float getTip(){
        return tip;
    }

    // what this friend should pay (equal split: everyone's share is the same)
    public float getShareOf(String name){
        Float value = owed.get(name);
        return value == null ? share : value;
    }

    public float getShare(){
        return share;
    }

    public float getEffectiveTotal(){
        return effectiveTotal;
    }

    public float getNet(String name){
        Float value = netBalances.get(name);
        return value == null ? 0f : value;
    }

    public Ledger<Settlement> getLedger(){
        return ledger;
    }
}