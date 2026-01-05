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
public class Vehicule {
    private int id;
    private int proprietaireId;
    private String plaque;
    private String type; // 'voiture', 'moto', 'velo'
    private String marque;
    private String couleur;

    // Constructeurs
    public Vehicule() {
    }

    public Vehicule(int id, int proprietaireId, String plaque, String type, String marque, String couleur) {
        this.id = id;
        this.proprietaireId = proprietaireId;
        this.plaque = plaque;
        this.type = type;
        this.marque = marque;
        this.couleur = couleur;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProprietaireId() {
        return proprietaireId;
    }

    public void setProprietaireId(int proprietaireId) {
        this.proprietaireId = proprietaireId;
    }

    public String getPlaque() {
        return plaque;
    }

    public void setPlaque(String plaque) {
        this.plaque = plaque;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    @Override
    public String toString() {
        return "Vehicule{" +
                "id=" + id +
                ", proprietaireId=" + proprietaireId +
                ", plaque='" + plaque + '\'' +
                ", type='" + type + '\'' +
                ", marque='" + marque + '\'' +
                ", couleur='" + couleur + '\'' +
                '}';
    }

    public String getModele() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
