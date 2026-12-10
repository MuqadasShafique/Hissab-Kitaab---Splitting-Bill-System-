package SplittingBills;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Theme {
    public static final Color BACKGROUND   = new Color(0xF5F7FA);
    public static final Color CARD         = Color.WHITE;
    public static final Color PRIMARY      = new Color(0x3A7CA5);
    public static final Color PRIMARY_DARK = new Color(0x2F6690);
    public static final Color HIGHLIGHT    = new Color(0xD9EAF3);
    public static final Color GREEN        = new Color(0x3E9B6B);
    public static final Color RED          = new Color(0xC9594F);
    public static final Color TEXT         = new Color(0x2B2F36);
    public static final Color BORDER       = new Color(0xD8DEE6);

    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);

    private Theme(){ }

    // call once, before any window is created
    public static void useLookAndFeel(){
        try{
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        }catch(Exception e){
            System.out.println("Could not set look and feel: " + e.getMessage());
        }
    }

    // colours a component and everything inside it
    public static void apply(Component c, Color bg){
        if(c == null){
            return;
        }
        if(c instanceof JButton){
            styleButton((JButton) c);
        }else if(c instanceof JToggleButton){          // radio buttons and checkboxes
            JToggleButton t = (JToggleButton) c;
            t.setBackground(bg);
            t.setForeground(TEXT);
            t.setFocusPainted(false);
        }else if(c instanceof JScrollPane){
            JScrollPane sp = (JScrollPane) c;
            sp.setBorder(BorderFactory.createLineBorder(BORDER));
            sp.getViewport().setBackground(CARD);
            apply(sp.getViewport().getView(), CARD);
        }else if(c instanceof JTextComponent){
            JTextComponent t = (JTextComponent) c;
            t.setBackground(CARD);
            t.setForeground(TEXT);
            t.setCaretColor(PRIMARY_DARK);
            t.setSelectionColor(HIGHLIGHT);
            t.setSelectedTextColor(TEXT);
            if(c instanceof JTextField){
                t.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)));
            }
        }else if(c instanceof JTabbedPane){
            JTabbedPane tp = (JTabbedPane) c;
            tp.setBackground(bg);
            tp.setForeground(TEXT);
            for(Component child : tp.getComponents()){
                apply(child, CARD);
            }
        }else if(c instanceof JPanel){
            JPanel p = (JPanel) c;
            Color inner = bg;
            if(p.getBorder() instanceof TitledBorder){
                TitledBorder tb = (TitledBorder) p.getBorder();
                tb.setTitleColor(PRIMARY_DARK);
                tb.setTitleFont(BOLD);
                tb.setBorder(BorderFactory.createLineBorder(BORDER));
                inner = CARD;                          // titled boxes become white cards
            }
            p.setBackground(inner);
            for(Component child : p.getComponents()){
                apply(child, inner);
            }
        }
    }

    public static void styleButton(final JButton b){
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseEntered(MouseEvent e){
                b.setBackground(PRIMARY_DARK);
            }
            @Override
            public void mouseExited(MouseEvent e){
                b.setBackground(PRIMARY);
            }
        });
    }
}