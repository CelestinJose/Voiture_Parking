/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package dao;

/**
 *
 * @author José Célestin
 */
import dao.EmplacementParking;
import dao.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmplacementParkingDAO {

    private Connection connection;

    public EmplacementParkingDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    // Nouveau constructeur avec connection
    public EmplacementParkingDAO(Connection connection) {
        this.connection = connection;
    }

    // Ajouter un emplacement
    public boolean ajouter(EmplacementParking emplacement) {
        String sql = "INSERT INTO emplacement_parking (code_emplacement, type_emplacement, disponible) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, emplacement.getCodeEmplacement());
            stmt.setString(2, emplacement.getTypeEmplacement());
            stmt.setBoolean(3, emplacement.isDisponible());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        emplacement.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'ajout de l'emplacement: " + ex.getMessage());
        }
        return false;
    }

    // Modifier un emplacement
    public boolean modifier(EmplacementParking emplacement) {
        String sql = "UPDATE emplacement_parking SET code_emplacement = ?, type_emplacement = ?, disponible = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, emplacement.getCodeEmplacement());
            stmt.setString(2, emplacement.getTypeEmplacement());
            stmt.setBoolean(3, emplacement.isDisponible());
            stmt.setInt(4, emplacement.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la modification de l'emplacement: " + ex.getMessage());
        }
        return false;
    }

    // Supprimer un emplacement
    public boolean supprimer(int id) {
        String sql = "DELETE FROM emplacement_parking WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression de l'emplacement: " + ex.getMessage());
        }
        return false;
    }

    // Récupérer un emplacement par son ID
    public EmplacementParking getById(int id) {
        String sql = "SELECT * FROM emplacement_parking WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new EmplacementParking(
                        rs.getInt("id"),
                        rs.getString("code_emplacement"),
                        rs.getString("type_emplacement"),
                        rs.getBoolean("disponible")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération de l'emplacement: " + ex.getMessage());
        }
        return null;
    }

    // Récupérer tous les emplacements
    public List<EmplacementParking> getAll() {
        List<EmplacementParking> emplacements = new ArrayList<>();
        String sql = "SELECT * FROM emplacement_parking";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                emplacements.add(new EmplacementParking(
                        rs.getInt("id"),
                        rs.getString("code_emplacement"),
                        rs.getString("type_emplacement"),
                        rs.getBoolean("disponible")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des emplacements: " + ex.getMessage());
        }
        return emplacements;
    }

    // Récupérer les emplacements disponibles par type
    public List<EmplacementParking> getDisponiblesByType(String type) {
        List<EmplacementParking> emplacements = new ArrayList<>();
        String sql = "SELECT * FROM emplacement_parking WHERE type_emplacement = ? AND disponible = TRUE";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                emplacements.add(new EmplacementParking(
                        rs.getInt("id"),
                        rs.getString("code_emplacement"),
                        rs.getString("type_emplacement"),
                        rs.getBoolean("disponible")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des emplacements disponibles: " + ex.getMessage());
        }
        return emplacements;
    }

    // Marquer un emplacement comme occupé
    public boolean occuperEmplacement(int id) {
        String sql = "UPDATE emplacement_parking SET disponible = FALSE WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'occupation de l'emplacement: " + ex.getMessage());
        }
        return false;
    }

    // Marquer un emplacement comme disponible
    public boolean libererEmplacement(int id) {
        String sql = "UPDATE emplacement_parking SET disponible = TRUE WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la libération de l'emplacement: " + ex.getMessage());
        }
        return false;
    }

    // Dans EmplacementParkingDAO.java, ajoutez:
    public List<EmplacementParking> getDisponibles() {
        List<EmplacementParking> emplacements = new ArrayList<>();
        String sql = "SELECT * FROM emplacement_parking WHERE disponible = TRUE";
        // ... (même implémentation que getDisponiblesByType sans le filtre type)
        return emplacements;
    }

    public boolean estDisponible(int emplacementId) {
        String sql = "SELECT disponible FROM emplacement_parking WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, emplacementId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("disponible");
            }
        } catch (SQLException ex) {
            System.err.println("Erreur vérification disponibilité: " + ex.getMessage());
        }
        return false;
    }
    
       // Statistique //

    public int getNombrePlacesDisponibles() throws SQLException {
    String query = "SELECT COUNT(*) FROM emplacement_parking WHERE disponible = TRUE";
    try (Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {
        return rs.next() ? rs.getInt(1) : 0;
    }
}

public int getNombreTotalPlaces() throws SQLException {
    String query = "SELECT COUNT(*) FROM emplacement_parking";
    try (Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {
        return rs.next() ? rs.getInt(1) : 0;
    }
}


//chart//


// Recherche //

public List<EmplacementParking> rechercher(String terme) throws Exception {
    String sql = "SELECT * FROM emplacement_parking WHERE " +
                 "code_emplacement LIKE ? OR " +
                 "type_emplacement LIKE ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
         
        String likeTerm = "%" + terme + "%";
        stmt.setString(1, likeTerm);
        stmt.setString(2, likeTerm);
        
        ResultSet rs = stmt.executeQuery();
        List<EmplacementParking> resultats = new ArrayList<>();
        
        while (rs.next()) {
            EmplacementParking e = new EmplacementParking();
            e.setId(rs.getInt("id"));
            e.setCodeEmplacement(rs.getString("code_emplacement"));
            e.setTypeEmplacement(rs.getString("type_emplacement"));
            e.setDisponible(rs.getBoolean("disponible"));
            resultats.add(e);
        }
        
        return resultats;
    }
}

}
