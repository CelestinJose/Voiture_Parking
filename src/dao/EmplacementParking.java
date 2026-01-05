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
public class EmplacementParking {

    private int id;
    private String codeEmplacement;
    private String typeEmplacement; // 'voiture', 'moto', 'velo'
    private boolean disponible;

    // Constructeurs
    public EmplacementParking() {
    }

    public EmplacementParking(int id, String codeEmplacement, String typeEmplacement, boolean disponible) {
        this.id = id;
        this.codeEmplacement = codeEmplacement;
        this.typeEmplacement = typeEmplacement;
        this.disponible = disponible;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodeEmplacement() {
        return codeEmplacement;
    }

    public void setCodeEmplacement(String codeEmplacement) {
        this.codeEmplacement = codeEmplacement;
    }

    public String getTypeEmplacement() {
        return typeEmplacement;
    }

    public void setTypeEmplacement(String typeEmplacement) {
        this.typeEmplacement = typeEmplacement;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return codeEmplacement + " (" + typeEmplacement + ") - " + (disponible ? "Disponible" : "Occupé");
    }
}
