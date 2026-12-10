package SplittingBills;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FileManager {

    public static class SavedBill {
        public String billName;
        public String totalText;
        public BillType type;
        public boolean discountEnabled;
        public String discountText;
        public ArrayList<Friends> friends = new ArrayList<>();
    }

    public static void save(String path, String billName, String totalText, BillType type,
                            boolean discountEnabled, String discountText,
                            ArrayList<Friends> friends) throws IOException {
        BufferedWriter writer = null;
        try{
            writer = new BufferedWriter(new FileWriter(path));
            writer.write("BILL|" + clean(billName) + "|" + clean(totalText) + "|" + type.name()
                         + "|" + discountEnabled + "|" + clean(discountText));
            writer.newLine();
            for(Friends f : friends){
                writer.write("FRIEND|" + clean(f.getName()) + "|" + f.getAmountpaid());
                writer.newLine();
            }
        }finally{
            if(writer != null){
                writer.close();
            }
        }
    }

    public static SavedBill load(String path) throws IOException, InvalidAmountException {
        SavedBill data = new SavedBill();
        BufferedReader reader = null;
        try{
            reader = new BufferedReader(new FileReader(path));
            String line = reader.readLine();
            if(line == null || !line.startsWith("BILL|")){
                throw new IOException("This is not a valid HissabKitaab file");
            }
            String[] p = line.split("\\|", -1);
            if(p.length < 6){
                throw new IOException("The file is damaged (bill line is incomplete)");
            }
            data.billName = p[1];
            data.totalText = p[2];
            data.type = BillType.valueOf(p[3]);
            data.discountEnabled = Boolean.parseBoolean(p[4]);
            data.discountText = p[5];

            while((line = reader.readLine()) != null){
                if(line.startsWith("FRIEND|")){
                    String[] f = line.split("\\|", -1);
                    if(f.length < 3){
                        throw new IOException("The file is damaged (friend line is incomplete)");
                    }
                    float paid = Float.parseFloat(f[2]);
                    Friends friend = new RegularMember(f[1], 0);
                    if(paid > 0){
                        friend.payAmount(paid);
                    }
                    data.friends.add(friend);
                }
            }
        }finally{
            if(reader != null){
                reader.close();
            }
        }
        return data;
    }

    private static String clean(String text){
        return text == null ? "" : text.replace("|", " ").trim();
    }
}