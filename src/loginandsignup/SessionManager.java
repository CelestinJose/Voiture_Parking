/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package loginandsignup;

/**
 *
 * @author José Célestin
 */
public class SessionManager {
    private static SessionManager instance;
    private String email;
    private String fullName;
    private int userId; // Ajoutez d'autres informations utilisateur si nécessaire

    private SessionManager() {
        // Constructeur privé pour empêcher l'instanciation directe
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void createSession(String email, String fullName, int userId) {
        this.email = email;
        this.fullName = fullName;
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public int getUserId() {
        return userId;
    }

    public void clearSession() {
        email = null;
        fullName = null;
        userId = 0;
    }

    public boolean isLoggedIn() {
        return email != null;
    }
}
