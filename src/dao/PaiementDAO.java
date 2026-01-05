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
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
//import org.jfree.data.general.DefaultPieDataset;

public class PaiementDAO {

    private Connection connection;

    public PaiementDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    public PaiementDAO(Connection connection) {
        this.connection = connection;
    }

    // Ajouter un paiement
    public boolean ajouter(Paiement paiement) {
        String query = "INSERT INTO paiement (reservation_id, montant, date_paiement, mode_paiement, statut) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, paiement.getReservationId());
            stmt.setDouble(2, paiement.getMontant());
            stmt.setTimestamp(3, new Timestamp(paiement.getDatePaiement().getTime()));
            stmt.setString(4, paiement.getModePaiement());
            stmt.setString(5, paiement.getStatut());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        paiement.setId(rs.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Obtenir un paiement par ID
    public Paiement getById(int id) {
        String query = "SELECT * FROM paiement WHERE id = ?";
        Paiement paiement = null;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                paiement = new Paiement();
                paiement.setId(rs.getInt("id"));
                paiement.setReservationId(rs.getInt("reservation_id"));
                paiement.setMontant(rs.getDouble("montant"));
                paiement.setDatePaiement(rs.getTimestamp("date_paiement"));
                paiement.setModePaiement(rs.getString("mode_paiement"));
                paiement.setStatut(rs.getString("statut"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return paiement;
    }

    // Obtenir tous les paiements
    public List<Paiement> getAll() throws SQLException {
        List<Paiement> paiements = new ArrayList<>();
        String query = "SELECT * FROM paiement";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Paiement paiement = new Paiement();
                paiement.setId(rs.getInt("id"));
                paiement.setReservationId(rs.getInt("reservation_id"));
                paiement.setMontant(rs.getDouble("montant"));
                paiement.setDatePaiement(rs.getTimestamp("date_paiement"));
                paiement.setModePaiement(rs.getString("mode_paiement"));
                paiement.setStatut(rs.getString("statut"));

                paiements.add(paiement);
            }
        }
        return paiements;
    }

    // Mettre à jour un paiement
    public boolean modifier(Paiement paiement) {
        String query = "UPDATE paiement SET reservation_id = ?, montant = ?, date_paiement = ?, "
                + "mode_paiement = ?, statut = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, paiement.getReservationId());
            stmt.setDouble(2, paiement.getMontant());
            stmt.setTimestamp(3, new Timestamp(paiement.getDatePaiement().getTime()));
            stmt.setString(4, paiement.getModePaiement());
            stmt.setString(5, paiement.getStatut());
            stmt.setInt(6, paiement.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Supprimer un paiement
    public boolean supprimer(int id) {
        String sql = "DELETE FROM paiement WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            System.err.println("Erreur suppression: " + ex.getMessage());
            return false;
        }
    }

    // Obtenir les paiements d'une réservation spécifique
    public List<Paiement> getByReservationId(int reservationId) {
        List<Paiement> paiements = new ArrayList<>();
        String query = "SELECT * FROM paiement WHERE reservation_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Paiement paiement = new Paiement();
                paiement.setId(rs.getInt("id"));
                paiement.setReservationId(rs.getInt("reservation_id"));
                paiement.setMontant(rs.getDouble("montant"));
                paiement.setDatePaiement(rs.getTimestamp("date_paiement"));
                paiement.setModePaiement(rs.getString("mode_paiement"));
                paiement.setStatut(rs.getString("statut"));

                paiements.add(paiement);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return paiements;
    }

    // Vérifier si une réservation a été payée
    public boolean estReservationPayee(int reservationId) {
        String query = "SELECT COUNT(*) FROM paiement WHERE reservation_id = ? AND statut = 'payé'";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

// Obtenir le montant total payé pour une réservation
    public double getMontantTotalPaye(int reservationId) {
        String query = "SELECT SUM(montant) FROM paiement WHERE reservation_id = ? AND statut = 'payé'";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Statistique //
    public Map<String, Integer> getStatsModesPaiementText() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();

        // Utilisez COALESCE pour gérer les valeurs NULL et TRIM pour nettoyer
        String query = "SELECT "
                + "CASE "
                + "  WHEN mode_paiement IS NULL THEN 'Non spécifié' "
                + "  WHEN TRIM(mode_paiement) = '' THEN 'Non spécifié' "
                + "  ELSE LOWER(TRIM(mode_paiement)) "
                + "END as mode, "
                + "COUNT(*) as count "
                + "FROM paiement "
                + "WHERE statut = 'payé' "
                + // Seulement les paiements effectués
                "GROUP BY "
                + "CASE "
                + "  WHEN mode_paiement IS NULL THEN 'Non spécifié' "
                + "  WHEN TRIM(mode_paiement) = '' THEN 'Non spécifié' "
                + "  ELSE LOWER(TRIM(mode_paiement)) "
                + "END";

        try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String mode = rs.getString("mode");
                int count = rs.getInt("count");
                stats.put(mode, count);
            }

            // Si aucun résultat, initialiser avec des zéros
            if (stats.isEmpty()) {
                stats.put("espèce", 0);
                stats.put("mobile money", 0);
            }

        } catch (SQLException e) {
            System.err.println("Erreur getStatsModesPaiementText: " + e.getMessage());
            // Retourner des valeurs par défaut en cas d'erreur
            stats.put("espèce", 0);
            stats.put("mobile money", 0);
        }

        return stats;
    }

    public double getRevenusAujourdhui() throws SQLException {
        String query = "SELECT SUM(montant) FROM paiement WHERE DATE(date_paiement) = CURRENT_DATE";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    public List<Integer> getReservationsPayees() throws Exception {
        List<Integer> reservationsPayees = new ArrayList<>();
        String sql = "SELECT DISTINCT reservation_id FROM paiement";

        try (
                PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                reservationsPayees.add(rs.getInt("reservation_id"));
            }
        }

        return reservationsPayees;
    }

    // Chart//
    public Map<String, Double> getRevenusParPeriode(String periode) throws SQLException {
        Map<String, Double> revenus = new LinkedHashMap<>();
        String sql = "";

        switch (periode.toLowerCase()) {
            case "jour":
                sql = "SELECT DATE_FORMAT(date_paiement, '%Y-%m-%d') as date, SUM(montant) as total "
                        + "FROM paiement GROUP BY DATE_FORMAT(date_paiement, '%Y-%m-%d') "
                        + "ORDER BY date DESC LIMIT 7";
                break;
            case "mois":
                sql = "SELECT DATE_FORMAT(date_paiement, '%Y-%m') as date, SUM(montant) as total "
                        + "FROM paiement GROUP BY DATE_FORMAT(date_paiement, '%Y-%m') "
                        + "ORDER BY date DESC LIMIT 6";
                break;
            case "année":
                sql = "SELECT DATE_FORMAT(date_paiement, '%Y') as date, SUM(montant) as total "
                        + "FROM paiement GROUP BY DATE_FORMAT(date_paiement, '%Y') "
                        + "ORDER BY date DESC LIMIT 5";
                break;
        }

        try (
                PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                revenus.put(rs.getString("date"), rs.getDouble("total"));
            }
        }

        return revenus;
    }

    // Recherche //
    public List<Paiement> rechercher(String terme) throws Exception {
        List<Paiement> resultats = new ArrayList<>();
        String sql = "SELECT * FROM paiement WHERE "
                + "id LIKE ? OR "
                + "reservation_id LIKE ? OR "
                + "montant LIKE ? OR "
                + "mode_paiement LIKE ? OR "
                + "statut LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            String likeTerm = "%" + terme + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            stmt.setString(4, likeTerm);
            stmt.setString(5, likeTerm);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Paiement p = new Paiement();
                    p.setId(rs.getInt("id"));
                    p.setReservationId(rs.getInt("reservation_id"));
                    p.setMontant(rs.getDouble("montant"));
                    p.setDatePaiement(rs.getDate("date_paiement"));
                    p.setModePaiement(rs.getString("mode_paiement"));
                    p.setStatut(rs.getString("statut"));
                    resultats.add(p);
                }
            }
        }
        return resultats;
    }

}
