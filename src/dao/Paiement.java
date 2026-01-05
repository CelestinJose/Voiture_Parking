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
import java.util.Date;

public class Paiement {

    private int id;
    private int reservationId;
    private double montant;
    private Date datePaiement;
    private String modePaiement; // "espèce", "mobile money", "carte"
    private String statut; // "payé", "en attente"

    // Constructeurs
    public Paiement() {
    }

    public Paiement(int reservationId, double montant, Date datePaiement,
            String modePaiement, String statut) {
        this.reservationId = reservationId;
        this.montant = montant;
        this.datePaiement = datePaiement;
        this.modePaiement = modePaiement;
        this.statut = statut;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public Date getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(Date datePaiement) {
        this.datePaiement = datePaiement;
    }

    public String getModePaiement() {
        return modePaiement;
    }

    public void setModePaiement(String modePaiement) {
        this.modePaiement = modePaiement;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        return "Paiement{"
                + "id=" + id
                + ", reservationId=" + reservationId
                + ", montant=" + montant
                + ", datePaiement=" + datePaiement
                + ", modePaiement='" + modePaiement + '\''
                + ", statut='" + statut + '\''
                + '}';
    }
}
