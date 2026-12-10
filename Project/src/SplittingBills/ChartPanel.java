package SplittingBills;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ChartPanel extends JPanel {
    private static final Color[] SLICES = {
        new Color(0x3A7CA5), new Color(0x81C3D7), new Color(0x2F6690),
        new Color(0x6FA8C9), new Color(0xA9D6E5), new Color(0x4F9DB8),
        new Color(0x1F4E79), new Color(0x8FBFD9)
    };
    private static final Color SHARE_COLOR = new Color(0xA9D6E5);

    private String[] names = new String[0];
    private float[] paid = new float[0];
    private float[] shares = new float[0];
    private boolean pieMode = true;

    public ChartPanel(){
        setBackground(Theme.CARD);
        setPreferredSize(new Dimension(520, 230));
    }

    public void setData(ArrayList<Friends> friends, SplitCalculator calc){
    names = new String[friends.size()];
    paid = new float[friends.size()];
    shares = new float[friends.size()];
        for(int i = 0; i < friends.size(); i++){
            names[i] = friends.get(i).getName();
            paid[i] = friends.get(i).getAmountpaid();
            shares[i] = calc.getShareOf(names[i]);
        }
        repaint();
    }

    public void clear(){
        names = new String[0];
        paid = new float[0];
        shares = new float[0];
        repaint();
    }

    public void toggleMode(){
        pieMode = !pieMode;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        if(names.length == 0){
            drawMessage(g2, "Split a bill to see the chart");
        }else if(pieMode){
            drawPie(g2);
        }else{
            drawBars(g2);
        }
        g2.dispose();
    }

    private void drawMessage(Graphics2D g2, String msg){
        g2.setColor(Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
    }

    private void drawPie(Graphics2D g2){
        float total = 0;
        for(float p : paid){
            total += p;
        }
        if(total <= 0){
            drawMessage(g2, "Nobody has paid anything yet");
            return;
        }
        int size = Math.min(getHeight() - 30, getWidth() / 2);
        int x = 20;
        int y = (getHeight() - size) / 2;

        float used = 0;
        for(int i = 0; i < names.length; i++){
            int startAngle = Math.round(used / total * 360);
            used += paid[i];
            int endAngle = Math.round(used / total * 360);
            g2.setColor(SLICES[i % SLICES.length]);
            g2.fillArc(x, y, size, size, 90 - startAngle, -(endAngle - startAngle));
            g2.setColor(Color.WHITE);                       // thin white line between slices
            g2.setStroke(new BasicStroke(2f));
            g2.drawArc(x, y, size, size, 90 - startAngle, -(endAngle - startAngle));
        }

        int rowH = 20;
        int lx = x + size + 25;
        int ly = Math.max(10, (getHeight() - names.length * rowH) / 2);
        for(int i = 0; i < names.length; i++){
            g2.setColor(SLICES[i % SLICES.length]);
            g2.fillRect(lx, ly + i * rowH, 12, 12);
            g2.setColor(Theme.TEXT);
            String text = String.format("%s  %.0f (%.0f%%)",
                shorten(names[i], 12), paid[i], paid[i] / total * 100);
            g2.drawString(text, lx + 18, ly + i * rowH + 11);
        }
    }

    private void drawBars(Graphics2D g2){
        int left = 20, right = 15, top = 35, bottom = 35;
        int w = getWidth() - left - right;
        int h = getHeight() - top - bottom;
        float max = 0;
        for(int i = 0; i < paid.length; i++){
            max = Math.max(max, Math.max(paid[i], shares[i]));
        }
        if(max <= 0){
            drawMessage(g2, "Nothing to show yet");
            return;
        }

        g2.setColor(Theme.PRIMARY);
        g2.fillRect(left, 10, 12, 12);
        g2.setColor(Theme.TEXT);
        g2.drawString("Paid", left + 18, 21);
        g2.setColor(SHARE_COLOR);
        g2.fillRect(left + 70, 10, 12, 12);
        g2.setColor(Theme.TEXT);
        g2.drawString("Share (should pay)", left + 88, 21);

        g2.setColor(Theme.BORDER);
        g2.drawLine(left, top + h, left + w, top + h);

        int groupW = w / names.length;
        int barW = Math.max(6, Math.min(40, (groupW - 10) / 2));
        FontMetrics fm = g2.getFontMetrics();
        for(int i = 0; i < names.length; i++){
            int gx = left + i * groupW + (groupW - 2 * barW) / 2;
            int paidH = (int) (paid[i] / max * h);
            int shareH = (int) (shares[i] / max * h);

            g2.setColor(Theme.PRIMARY);
            g2.fillRect(gx, top + h - paidH, barW, paidH);
            g2.setColor(SHARE_COLOR);
            g2.fillRect(gx + barW, top + h - shareH, barW, shareH);

            g2.setColor(Theme.TEXT);
            String pv = String.format("%.0f", paid[i]);
            g2.drawString(pv, gx + (barW - fm.stringWidth(pv)) / 2, top + h - paidH - 4);

            String label = shorten(names[i], 10);
            g2.drawString(label, gx + barW - fm.stringWidth(label) / 2, top + h + 16);
        }
    }

    private String shorten(String text, int max){
        return text.length() > max ? text.substring(0, max - 2) + ".." : text;
    }
}