package SplittingBills;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

public class LoginFrame extends JFrame implements ActionListener {
    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);
    private final JButton loginButton = new JButton("Login");
    private final JButton registerButton = new JButton("Register");
    private UserManager users;

    public LoginFrame(){
        super("HissabKitaab - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Welcome to HissabKitaab", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Theme.PRIMARY_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 20));
        form.add(new JLabel("Username:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.add(loginButton);
        buttons.add(registerButton);
        add(buttons, BorderLayout.SOUTH);

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        getRootPane().setDefaultButton(loginButton);     // Enter key = Login

        try{
            users = new UserManager();
        }catch(IOException e){
            JOptionPane.showMessageDialog(this, "Could not read the users file: " + e.getMessage(),
                "Problem", JOptionPane.ERROR_MESSAGE);
        }
        Theme.apply(getContentPane(), Theme.BACKGROUND);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(users == null){
            JOptionPane.showMessageDialog(this, "User data is not available. Restart the program.",
                "Problem", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String name = userField.getText();
        String pass = new String(passField.getPassword());
        try{
            if(e.getSource() == registerButton){
                users.register(name, pass);
                JOptionPane.showMessageDialog(this, "Account created. You can login now.");
            }else if(e.getSource() == loginButton){
                if(users.login(name, pass)){
                    openApp(name.trim());
                }else{
                    JOptionPane.showMessageDialog(this, "Wrong username or password",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }catch(InvalidAmountException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Problem", JOptionPane.ERROR_MESSAGE);
        }catch(IOException ex){
            JOptionPane.showMessageDialog(this, "File problem: " + ex.getMessage(),
                "Problem", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openApp(String username){
        HissabKitaabApp app = new HissabKitaabApp();
        app.setTitle(app.getTitle() + "  (user: " + username + ")");
        app.setVisible(true);
        dispose();
    }
}