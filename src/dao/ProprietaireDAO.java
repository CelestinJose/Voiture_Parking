package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import dao.Proprietaire;
import dao.DatabaseConnection;

public class ProprietaireDAO {

    private Connection conn;

    public ProprietaireDAO() {
        conn = DatabaseConnection.getConnection();
    }
    
     // Nouveau constructeur avec connection
    public ProprietaireDAO(Connection connection) {
        this.conn = connection;
    }

    // Ajouter un propriétaire
    public boolean ajouter(Proprietaire p) {
        String sql = "INSERT INTO proprietaire (nom, prenom, telephone) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getPrenom());
            stmt.setString(3, p.getTelephone());
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erreur ajout: " + ex.getMessage());
            return false;
        }
    }

    // Modifier un propriétaire
    public boolean modifier(Proprietaire p) {
        String sql = "UPDATE proprietaire SET nom = ?, prenom = ?, telephone = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getPrenom());
            stmt.setString(3, p.getTelephone());
            stmt.setInt(4, p.getId());
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erreur modification: " + ex.getMessage());
            return false;
        }
    }

    // Supprimer un propriétaire
    public boolean supprimer(int id) {
        String sql = "DELETE FROM proprietaire WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erreur suppression: " + ex.getMessage());
            return false;
        }
    }

    // Récupérer un propriétaire par ID
    public Proprietaire getProprietaire(int id) {
        String sql = "SELECT * FROM proprietaire WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Proprietaire(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Erreur récupération: " + ex.getMessage());
        }
        return null;
    }

    // Récupérer tous les propriétaires
    public List<Proprietaire> getTous() {
        List<Proprietaire> liste = new ArrayList<>();
        String sql = "SELECT * FROM proprietaire";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Proprietaire p = new Proprietaire(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone")
                );
                liste.add(p);
            }
        } catch (SQLException ex) {
            System.err.println("Erreur liste: " + ex.getMessage());
        }
        return liste;
    }
    
    
    // Recherche//
    
    public List<Proprietaire> rechercher(String terme) throws Exception {
    String sql = "SELECT * FROM proprietaire WHERE " +
                 "nom LIKE ? OR " +
                 "prenom LIKE ? OR " +
                 "telephone LIKE ?";
    
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
         
        String likeTerm = "%" + terme + "%";
        stmt.setString(1, likeTerm);
        stmt.setString(2, likeTerm);
        stmt.setString(3, likeTerm);
        
        ResultSet rs = stmt.executeQuery();
        List<Proprietaire> resultats = new ArrayList<>();
        
        while (rs.next()) {
            Proprietaire p = new Proprietaire();
            p.setId(rs.getInt("id"));
            p.setNom(rs.getString("nom"));
            p.setPrenom(rs.getString("prenom"));
            p.setTelephone(rs.getString("telephone"));
            resultats.add(p);
        }
        
        return resultats;
    }
}
}

