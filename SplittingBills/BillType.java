package SplittingBills;

public enum BillType {
    LUNCH("Lunch"),
    DINNER("Dinner");

    private final String label;

    BillType(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }

    public Bills create(String billName, float totalAmount, Friends paidBY){
        switch(this){
            case DINNER:
                return new DinnerBill(billName, totalAmount, paidBY);
            case LUNCH:
            default:
                return new LunchBill(billName, totalAmount, paidBY);
        }
    }
}
