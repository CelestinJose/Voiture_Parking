package loginandsignup;

public class LoginAndSignUp {

    public static void main(String[] args) throws Exception {
        // Remplacer l'instance de Login par Home
        Home homeFrame = new Home();
        homeFrame.setVisible(true);
        homeFrame.pack();
        homeFrame.setLocationRelativeTo(null);
    }
}
