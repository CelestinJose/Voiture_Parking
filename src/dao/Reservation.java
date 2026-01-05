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

public class Reservation {
    private int id;
    private int vehiculeId;
    private int emplacementId;
    private Date dateEntree;
    private Date dateSortie;
    private String statut; // "en cours", "terminée"

    // Constructeurs
    public Reservation() {}

    public Reservation(int id, int vehiculeId, int emplacementId, 
                      Date dateEntree, Date dateSortie, String statut) {
        this.id = id;
        this.vehiculeId = vehiculeId;
        this.emplacementId = emplacementId;
        this.dateEntree = dateEntree;
        this.dateSortie = dateSortie;
        this.statut = statut;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(int vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public int getEmplacementId() {
        return emplacementId;
    }

    public void setEmplacementId(int emplacementId) {
        this.emplacementId = emplacementId;
    }

    public Date getDateEntree() {
        return dateEntree;
    }

    public void setDateEntree(Date dateEntree) {
        this.dateEntree = dateEntree;
    }

    public Date getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(Date dateSortie) {
        this.dateSortie = dateSortie;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        return "Reservation #" + id + " - Véhicule: " + vehiculeId + 
               ", Emplacement: " + emplacementId + ", Statut: " + statut;
    }
}
