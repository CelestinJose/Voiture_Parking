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
import dao.Reservation;
import dao.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private Connection connection;

    public ReservationDAO() {
        this.connection = DatabaseConnection.getConnection();
    }
    // Constructor with connection

    public ReservationDAO(Connection connection) {
        this.connection = connection;
    }

    // Ajouter une réservation
    public boolean ajouter(Reservation reservation) {
        String sql = "INSERT INTO reservation (vehicule_id, emplacement_id, date_entree, date_sortie, statut) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, reservation.getVehiculeId());
            stmt.setInt(2, reservation.getEmplacementId());
            stmt.setTimestamp(3, new Timestamp(reservation.getDateEntree().getTime()));

            if (reservation.getDateSortie() != null) {
                stmt.setTimestamp(4, new Timestamp(reservation.getDateSortie().getTime()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }

            stmt.setString(5, reservation.getStatut());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        reservation.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de l'ajout de la réservation: " + ex.getMessage());
        }
        return false;
    }

    // Modifier une réservation
    public boolean modifier(Reservation reservation) {
        String sql = "UPDATE reservation SET vehicule_id = ?, emplacement_id = ?, "
                + "date_entree = ?, date_sortie = ?, statut = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, reservation.getVehiculeId());
            stmt.setInt(2, reservation.getEmplacementId());
            stmt.setTimestamp(3, new Timestamp(reservation.getDateEntree().getTime()));

            if (reservation.getDateSortie() != null) {
                stmt.setTimestamp(4, new Timestamp(reservation.getDateSortie().getTime()));
            } else {
                stmt.setNull(4, Types.TIMESTAMP);
            }

            stmt.setString(5, reservation.getStatut());
            stmt.setInt(6, reservation.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la modification de la réservation: " + ex.getMessage());
        }
        return false;
    }

    // Supprimer une réservation
    public boolean supprimer(int id) {
        String sql = "DELETE FROM reservation WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression de la réservation: " + ex.getMessage());
        }
        return false;
    }

    // Récupérer une réservation par son ID
    public Reservation getById(int id) {
        String sql = "SELECT * FROM reservation WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Reservation(
                        rs.getInt("id"),
                        rs.getInt("vehicule_id"),
                        rs.getInt("emplacement_id"),
                        rs.getTimestamp("date_entree"),
                        rs.getTimestamp("date_sortie"),
                        rs.getString("statut")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération de la réservation: " + ex.getMessage());
        }
        return null;
    }

    // Récupérer toutes les réservations
    public List<Reservation> getAll() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("vehicule_id"),
                        rs.getInt("emplacement_id"),
                        rs.getTimestamp("date_entree"),
                        rs.getTimestamp("date_sortie"),
                        rs.getString("statut")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des réservations: " + ex.getMessage());
        }
        return reservations;
    }

    // Récupérer les réservations en cours
    public List<Reservation> getReservationsEnCours() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE statut = 'en cours'";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                reservations.add(new Reservation(
                        rs.getInt("id"),
                        rs.getInt("vehicule_id"),
                        rs.getInt("emplacement_id"),
                        rs.getTimestamp("date_entree"),
                        rs.getTimestamp("date_sortie"),
                        rs.getString("statut")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la récupération des réservations en cours: " + ex.getMessage());
        }
        return reservations;
    }

    // Terminer une réservation (mettre à jour statut et date de sortie)
    public boolean terminerReservation(int id) {
        String sql = "UPDATE reservation SET statut = 'terminée', date_sortie = NOW() WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la terminaison de la réservation: " + ex.getMessage());
        }
        return false;
    }

    public boolean vehiculeADejaReservation(int vehiculeId) {
        String sql = "SELECT COUNT(*) FROM reservation WHERE vehicule_id = ? AND statut = 'en cours'";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, vehiculeId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.err.println("Erreur vérification réservation véhicule: " + ex.getMessage());
        }
        return false;
    }

    public List<Reservation> getByStatut(String statut) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE statut = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statut);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reservation reservation = new Reservation();
                    reservation.setId(rs.getInt("id"));
                    reservation.setVehiculeId(rs.getInt("vehicule_id"));
                    reservation.setEmplacementId(rs.getInt("emplacement_id"));
                    reservation.setDateEntree(rs.getTimestamp("date_entree"));
                    reservation.setDateSortie(rs.getTimestamp("date_sortie"));
                    reservation.setStatut(rs.getString("statut"));
                    reservations.add(reservation);
                }
            }
        }
        return reservations;
    }

    public boolean vehiculeDejaReserve(int vehiculeId) throws Exception {
        String sql = "SELECT COUNT(*) FROM reservation WHERE vehicule_id = ? AND statut = 'en cours'";

        try (
                PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, vehiculeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Reservation> getReservationsActives() throws Exception {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservation WHERE statut = 'en cours'";

        try (
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Reservation r = new Reservation();
                r.setId(rs.getInt("id"));
                r.setVehiculeId(rs.getInt("vehicule_id"));
                r.setEmplacementId(rs.getInt("emplacement_id"));
                r.setDateEntree(rs.getDate("date_entree"));
                r.setDateSortie(rs.getDate("date_sortie"));
                r.setStatut(rs.getString("statut"));
                reservations.add(r);
            }
        }
        return reservations;
    }
    
    public String getReservationDetails(int reservationId) throws Exception {
    String sql = "SELECT v.marque, v.plaque, p.nom, p.prenom " +
                 "FROM reservation r " +
                 "JOIN vehicule v ON r.vehicule_id = v.id " +
                 "JOIN proprietaire p ON v.proprietaire_id = p.id " +
                 "WHERE r.id = ?";
    
    try (
         PreparedStatement stmt = connection.prepareStatement(sql)) {
        
        stmt.setInt(1, reservationId);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            String marque = rs.getString("marque");
            String plaque = rs.getString("plaque");
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            
            return String.format("%s %s (%s - %s)", nom, prenom, marque, plaque);
        }
    }
    
    return "Réservation #" + reservationId;
}

// Statistique //
    public int getNombreReservationsActives() throws SQLException {
        String query = "SELECT COUNT(*) FROM reservation WHERE statut = 'en cours'";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Recherche //
    public List<Reservation> rechercher(String terme) throws Exception {
        List<Reservation> resultats = new ArrayList<>();
        String sql = "SELECT r.* FROM reservation r "
                + "LEFT JOIN vehicule v ON r.vehicule_id = v.id "
                + "LEFT JOIN emplacement_parking e ON r.emplacement_id = e.id "
                + "LEFT JOIN proprietaire p ON v.proprietaire_id = p.id "
                + "WHERE r.id LIKE ? OR "
                + "v.plaque LIKE ? OR "
                + "v.type LIKE ? OR "
                + "v.marque LIKE ? OR "
                + "v.couleur LIKE ? OR "
                + "e.code_emplacement LIKE ? OR "
                + "e.type_emplacement LIKE ? OR "
                + "p.nom LIKE ? OR "
                + "p.prenom LIKE ? OR "
                + "r.statut LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            String likeTerm = "%" + terme + "%";
            for (int i = 1; i <= 10; i++) {
                stmt.setString(i, likeTerm);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Reservation r = new Reservation();
                    r.setId(rs.getInt("id"));
                    r.setVehiculeId(rs.getInt("vehicule_id"));
                    r.setEmplacementId(rs.getInt("emplacement_id"));
                    r.setDateEntree(rs.getDate("date_entree"));
                    r.setDateSortie(rs.getDate("date_sortie"));
                    r.setStatut(rs.getString("statut"));
                    resultats.add(r);
                }
            }
        }
        return resultats;
    }
}
