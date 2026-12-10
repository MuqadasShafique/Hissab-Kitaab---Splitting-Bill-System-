package SplittingBills;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private static final String FILE_NAME = "users.txt";

    // username -> hashed password
    private final HashMap<String, String> users = new HashMap<>();

    public UserManager() throws IOException {
        load();
    }

    private void load() throws IOException {
        File file = new File(FILE_NAME);
        if(!file.exists()){
            return;
        }
        BufferedReader reader = null;
        try{
            reader = new BufferedReader(new FileReader(file));
            String line;
            while((line = reader.readLine()) != null){
                String[] parts = line.split("\\|", -1);
                if(parts.length == 2){
                    users.put(parts[0], parts[1]);
                }
            }
        }finally{
            if(reader != null){
                reader.close();
            }
        }
    }

    private void save() throws IOException {
        BufferedWriter writer = null;
        try{
            writer = new BufferedWriter(new FileWriter(FILE_NAME));
            for(Map.Entry<String, String> e : users.entrySet()){
                writer.write(e.getKey() + "|" + e.getValue());
                writer.newLine();
            }
        }finally{
            if(writer != null){
                writer.close();
            }
        }
    }

    public void register(String username, String password) throws InvalidAmountException, IOException {
        String name = username.trim().toLowerCase();
        if(name.isEmpty() || name.contains("|")){
            throw new InvalidAmountException("Username cannot be empty or contain the | character");
        }
        if(password.length() < 4){
            throw new InvalidAmountException("Password must be at least 4 characters");
        }
        if(users.containsKey(name)){
            throw new InvalidAmountException("This username already exists");
        }
        users.put(name, hash(password));
        save();
    }

    public boolean login(String username, String password){
        String stored = users.get(username.trim().toLowerCase());
        return stored != null && stored.equals(hash(password));
    }

    private String hash(String password){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for(byte b : bytes){
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }catch(NoSuchAlgorithmException e){
            throw new IllegalStateException("Password hashing is not available");
        }
    }
}