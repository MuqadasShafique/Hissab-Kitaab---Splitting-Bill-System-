package SplittingBills;

import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReminderService{

    public static String buildMessage(Ledger<Settlement> ledger){
        return "PAYMENT REMINDER\n\nPlease settle these payments:\n\n" + ledger.toText();
    }

    // minutes <= 0 shows the reminder immediately
    public static void schedule(final Component parent, Ledger<Settlement> ledger, float minutes){
        final String message = buildMessage(ledger);
        if(minutes <= 0){
            JOptionPane.showMessageDialog(parent, message, "Reminder", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int delay=(int)(minutes * 60 * 1000);
        Timer timer=new Timer(delay, new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                JOptionPane.showMessageDialog(parent, message, "Reminder", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }
}