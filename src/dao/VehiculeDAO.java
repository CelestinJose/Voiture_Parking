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
import dao.Vehicule;
import dao.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculeDAO {

    private Connection connection;

    public VehiculeDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    
    // Nouveau constructeur avec connection
    public VehiculeDAO(Connection connection) {
        this.connection = connection;
    }

    // Ajouter un véhicule
    public boolean ajouter(Vehicule vehicule) {
        String sql = "INSERT INTO vehicule (proprietaire_id, plaque, type, marque, couleur) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, vehicule.getProprietaireId());
            stmt.setString(2, vehicule.getPlaque());
            stmt.setString(3, vehicule.getType());
            stmt.setString(4, vehicule.getMarque());
            stmt.setString(5, vehicule.getCouleur());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        vehicule.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'ajout du véhicule: " + ex.getMessage());
        }
        return false;
    }

    // Modifier un véhicule
    public boolean modifier(Vehicule vehicule) {
        String sql = "UPDATE vehicule SET proprietaire_id = ?, plaque = ?, type = ?, marque = ?, couleur = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, vehicule.getProprietaireId());
            stmt.setString(2, vehicule.getPlaque());
            stmt.setString(3, vehicule.getType());
            stmt.setString(4, vehicule.getMarque());
            stmt.setString(5, vehicule.getCouleur());
            stmt.setInt(6, vehicule.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la modification du véhicule: " + ex.getMessage());
        }
        return false;
    }

    // Supprimer un véhicule
    public boolean supprimer(int id) {
        String sql = "DELETE FROM vehicule WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression du véhicule: " + ex.getMessage());
        }
        return false;
    }

    // Récupérer un véhicule par son ID
    public Vehicule getById(int id) {
        String sql = "SELECT * FROM vehicule WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Vehicule(
                        rs.getInt("id"),
                        rs.getInt("proprietaire_id"),
                        rs.getString("plaque"),
                        rs.getString("type"),
                        rs.getString("marque"),
                        rs.getString("couleur")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération du véhicule: " + ex.getMessage());
        }
        return null;
    }

    // Récupérer tous les véhicules
    public List<Vehicule> getAll() {
        List<Vehicule> vehicules = new ArrayList<>();
        String sql = "SELECT * FROM vehicule";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                vehicules.add(new Vehicule(
                        rs.getInt("id"),
                        rs.getInt("proprietaire_id"),
                        rs.getString("plaque"),
                        rs.getString("type"),
                        rs.getString("marque"),
                        rs.getString("couleur")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des véhicules: " + ex.getMessage());
        }
        return vehicules;
    }

    // Récupérer les véhicules d'un propriétaire
    public List<Vehicule> getByProprietaire(int proprietaireId) {
        List<Vehicule> vehicules = new ArrayList<>();
        String sql = "SELECT * FROM vehicule WHERE proprietaire_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, proprietaireId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                vehicules.add(new Vehicule(
                        rs.getInt("id"),
                        rs.getInt("proprietaire_id"),
                        rs.getString("plaque"),
                        rs.getString("type"),
                        rs.getString("marque"),
                        rs.getString("couleur")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des véhicules du propriétaire: " + ex.getMessage());
        }
        return vehicules;
    }
    
    // Recherche //
    
    public List<Vehicule> rechercher(String terme) throws Exception {
    List<Vehicule> resultats = new ArrayList<>();
    String sql = "SELECT * FROM vehicule WHERE " +
                 "plaque LIKE ? OR " +
                 "type LIKE ? OR " +
                 "marque LIKE ? OR " +
                 "couleur LIKE ?";
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
         
        String likeTerm = "%" + terme + "%";
        stmt.setString(1, likeTerm);
        stmt.setString(2, likeTerm);
        stmt.setString(3, likeTerm);
        stmt.setString(4, likeTerm);
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Vehicule v = new Vehicule();
                v.setId(rs.getInt("id"));
                v.setProprietaireId(rs.getInt("proprietaire_id"));
                v.setPlaque(rs.getString("plaque"));
                v.setType(rs.getString("type"));
                v.setMarque(rs.getString("marque"));
                v.setCouleur(rs.getString("couleur"));
                resultats.add(v);
            }
        }
    }
    return resultats;
}
}
