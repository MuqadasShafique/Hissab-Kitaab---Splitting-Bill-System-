
package SplittingBills;

public class Main{
    public static void main(String[] args){
        Friends f1=new GroupLeader("Sadia", 100, 3);
        Friends f2=new RegularMember("Muqadas", 150);
        Friends f3=new RegularMember("Fatima", 50);

        // Late binding...Friends reference.. childs version runs
        Friends[] friends={ f1, f2, f3 };
        for(int i = 0; i < friends.length; i++){
            friends[i].displayInfo();
            friends[i].report();
        }

        // Array with an abstract parent reference
        Bills[] bills=new Bills[2];
        bills[0]=new DinnerBill("dinner", 5000, f1);
        bills[1]=new LunchBill("lunch", 5000, f2);

        for(int i = 0; i < bills.length; i++){
            bills[i].displayBills();
            System.out.println("share : 3 friends: " + bills[i].calculateShare(3));
            System.out.println("share with 20% discount: " + bills[i].calculateShare(3, 20));
            bills[i].printReceipt();
        }
        //try catch and finally 
        try{
            
            f1.payAmount(bills[0].getTotalAmount());
            f2.payAmount(-50);   
                              // invalid, so the exception is thrown
        }catch(InvalidAmountException e){
    
            System.out.println("Payment error: " + e.getMessage());
            
        }finally{
            System.out.println("Payment check finished");
        }

        Settlement s1=bills[0].createSettlement(f2, 3);
        Settlement s2=bills[1].createSettlement(f1, 2);
        s1.showSettlement();
        s2.showSettlement();

        // Interface used by two different classes
        Summarizable[] items={ f1, f2, s1, s2 };
        for(int i = 0; i < items.length; i++){
            items[i].printSummary();
        }

        // Interface variables (public static final)
        System.out.println("Currency: " + Payable.CURRENCY);
        System.out.println("Max payment: " + Payable.MAX_PAYMENT);
        // Payable.CURRENCY = "USD";   // ERROR: cannot assign a value to a final variable

        // Multiple inheritance through interfaces
        Payable p=f1;
        Reportable r=f1;
        Summarizable sm=f1;
        r.report();
        sm.printSummary();

        try{
            p.payAmount(200);
        }catch(InvalidAmountException e){
            System.out.println("Payment error: " + e.getMessage());
        }

        // Unchecked exception thrown from Bills
        try{
            bills[0].calculateShare(0);
        }catch(IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }

        // Built-in unchecked exception
    try{
        bills[5].displayBills();       // tries to use the 6th bill
    }catch(ArrayIndexOutOfBoundsException e){
        System.out.println("Error: wrong array index " + e.getMessage());
    }
      HissabKitaabApp.main(args);

    }
}
