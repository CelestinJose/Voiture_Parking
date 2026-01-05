/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package loginandsignup;

import dao.DatabaseConnection;
import dao.EmplacementParking;
import dao.EmplacementParkingDAO;
import dao.Proprietaire;
import dao.ProprietaireDAO;
import dao.Reservation;
import dao.ReservationDAO;
import dao.Vehicule;
import dao.VehiculeDAO;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 *
 * @author José Célestin
 */
public class Reser extends javax.swing.JPanel {

    /**
     * Creates new form Reser
     */
    public Reser() throws Exception {
        initComponents();

        // Initialisation de l'interface
        ModifierButtonRe.setEnabled(false);
        SupprimerButtonRe.setEnabled(false);
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Chargement initial des données
        chargerDonneesCombobox();
        rafraichirTableReservations();

        // Gestion améliorée de la sélection dans le tableau
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() >= 0) {
                handleRowSelection(jTable1.getSelectedRow());
            } else {
                clearFormFields();
            }
        });
    }

    private void handleRowSelection(int selectedRow) {
        try {
            int reservationId = (int) jTable1.getValueAt(selectedRow, 0);
            Reservation reservation = new ReservationDAO().getById(reservationId);

            if (reservation != null) {
                // DEBUG: Affiche les IDs importants
                System.out.println("ID Emplacement recherché: " + reservation.getEmplacementId());
                System.out.println("Contenu du ComboBox Emplacement:");
                for (int i = 0; i < EmplacReservationComboBox.getItemCount(); i++) {
                    System.out.println(" - " + EmplacReservationComboBox.getItemAt(i));
                }

                // Sélectionner le véhicule et l'emplacement
                selectItemInCombo(VehicReservationComboBox, reservation.getVehiculeId());
                selectItemInCombo(EmplacReservationComboBox, reservation.getEmplacementId());

                // Mettre à jour les dates
                EntreDateChooser.setDate(reservation.getDateEntree());
                SortieDateChooser.setDate(reservation.getDateSortie());

                // Activer les boutons de modification/suppression
                toggleButtons(true);

                // Stocker l'ID de la réservation sélectionnée pour modification
                ModifierButtonRe.putClientProperty("reservationId", reservationId);

                // Vérification finale
                Object selected = EmplacReservationComboBox.getSelectedItem();
                System.out.println("Emplacement sélectionné: " + (selected != null ? selected.toString() : "null"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la sélection: " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

// Méthode robuste pour sélection dans ComboBox
    private void selectItemInCombo(JComboBox<String> combo, int idToFind) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (item != null) {
                try {
                    int itemId = Integer.parseInt(item.split("\\|")[0].trim());
                    if (itemId == idToFind) {
                        combo.setSelectedIndex(i);
                        return;
                    }
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        }
        System.err.println("Emplacement ID " + idToFind + " non trouvé dans le ComboBox");
    }

// Méthodes utilitaires
    private void clearFormFields() {
        VehicReservationComboBox.setSelectedIndex(-1);
        EmplacReservationComboBox.setSelectedIndex(-1);
        EntreDateChooser.setDate(null);
        SortieDateChooser.setDate(null);
        toggleButtons(false);
    }

    private void chargerEmplacements() {
        try {
            EmplacementParkingDAO dao = new EmplacementParkingDAO();
            List<EmplacementParking> emplacements = dao.getDisponibles();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

            for (EmplacementParking e : emplacements) {
                // Format strict: "ID|Code (Type)"
                String item = String.format("%d|%s (%s)",
                        e.getId(), e.getCodeEmplacement(), e.getTypeEmplacement());
                model.addElement(item);
            }

            if (model.getSize() == 0) {
                model.addElement("0|Aucun emplacement disponible");
            }

            EmplacReservationComboBox.setModel(model);
            System.out.println("Emplacements chargés: " + model.getSize());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur de chargement des emplacements: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleButtons(boolean enabled) {
        ModifierButtonRe.setEnabled(enabled);
        SupprimerButtonRe.setEnabled(enabled);
        AjouterButtonRe.setEnabled(!enabled);
    }

    private void showError(String message, Exception ex) {
        System.err.println(message + ": " + ex.getMessage());
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
                message + ": " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public void chargerDonneesCombobox() throws Exception {
        // Charger les véhicules
        VehiculeDAO vehiculeDAO = new VehiculeDAO();
        ProprietaireDAO proprietaireDAO = new ProprietaireDAO();
        // NE PAS redéclarer ReservationDAO ici car il est déjà déclaré plus bas

        // Récupérer les données
        List<Vehicule> vehicules = vehiculeDAO.getAll();

        // Récupérer les réservations actives
        List<Reservation> reservationsActives = new ReservationDAO().getReservationsActives();

        // Identifier les véhicules réservés
        Set<Integer> vehiculesReserves = reservationsActives.stream()
                .map(Reservation::getVehiculeId)
                .collect(Collectors.toSet());

        // Modèle pour les véhicules
        DefaultComboBoxModel<String> modelVehicules = new DefaultComboBoxModel<>();

        for (Vehicule v : vehicules) {
            Proprietaire p = proprietaireDAO.getProprietaire(v.getProprietaireId());
            String nomProprietaire = (p != null) ? p.getNom() + " " + p.getPrenom() : "Propriétaire inconnu";

            String statut = vehiculesReserves.contains(v.getId()) ? "[RÉSERVÉ] " : "";
            String displayText = String.format("%d|%s%s %s %s (%s)",
                    v.getId(),
                    statut,
                    v.getMarque(),
                    v.getCouleur(),
                    v.getPlaque(),
                    nomProprietaire);

            modelVehicules.addElement(displayText);
        }

        if (modelVehicules.getSize() == 0) {
            modelVehicules.addElement("0|Aucun véhicule disponible");
        }

        VehicReservationComboBox.setModel(modelVehicules);
        VehicReservationComboBox.setRenderer(new VehiculeComboBoxRenderer());

        // Charger les emplacements
        try {
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO();
            List<EmplacementParking> tousEmplacements = emplacementDAO.getAll();

            // Récupérer la réservation en cours de modification pour exclure son emplacement actuel
            Integer reservationId = (Integer) ModifierButtonRe.getClientProperty("reservationId");
            Integer emplacementActuelId = null;

            if (reservationId != null) {
                ReservationDAO reservationDAO = new ReservationDAO(); // DÉCLARATION ICI seulement
                Reservation reservation = reservationDAO.getById(reservationId);
                if (reservation != null) {
                    emplacementActuelId = reservation.getEmplacementId();
                }
            }

            DefaultComboBoxModel<String> modelEmplacements = new DefaultComboBoxModel<>();
            for (EmplacementParking e : tousEmplacements) {
                String statut;

                // Si c'est l'emplacement actuel de la réservation en modification, le considérer comme disponible
                if (emplacementActuelId != null && e.getId() == emplacementActuelId) {
                    statut = "Disponible (actuel)";
                } else {
                    statut = e.isDisponible() ? "Disponible" : "Occupé";
                }

                String displayText = e.getId() + "|" + e.getCodeEmplacement()
                        + " (" + e.getTypeEmplacement() + ") - " + statut;
                modelEmplacements.addElement(displayText);
            }

            if (modelEmplacements.getSize() == 0) {
                modelEmplacements.addElement("0|Aucun emplacement");
            }

            EmplacReservationComboBox.setModel(modelEmplacements);
            EmplacReservationComboBox.setRenderer(new EmplacementComboBoxRenderer());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur technique lors du chargement des emplacements",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

// Nouveau renderer pour les véhicules
    class VehiculeComboBoxRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value != null) {
                String text = value.toString();

                // Appliquer le style uniquement si ce n'est pas le message "Aucun véhicule disponible"
                if (!text.startsWith("0|")) {
                    // Extraire l'ID et les informations
                    String[] parts = text.split("\\|", 2);
                    String idPart = parts[0];
                    String infoPart = parts.length > 1 ? parts[1] : "";

                    // Vérifier si réservé
                    boolean isReserved = infoPart.contains("[RÉSERVÉ]");

                    if (isReserved) {
                        // Enlever le tag [RÉSERVÉ] pour le remettre à la fin
                        String cleanInfo = infoPart.replace("[RÉSERVÉ]", "").trim();
                        // Format: ID|Info (en noir) + [RÉSERVÉ] (en rouge)
                        text = String.format("<html>%s| <font color='black'>%s</font> <font color='red'>[RÉSERVÉ]</font></html>",
                                idPart, cleanInfo);
                    } else {
                        // Format normal pour véhicule disponible
                        text = String.format("<html>%s| <font color='black'>%s</font></html>",
                                idPart, infoPart);
                    }
                }
                setText(text);
            }

            // Gestion de la sélection
            if (isSelected) {
                setBackground(list.getSelectionBackground());
                setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                setForeground(list.getForeground());
            }

            return this;
        }
    }

// Nouveau renderer pour les emplacements
    class EmplacementComboBoxRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value != null) {
                String text = value.toString();

                // Mettre "Occupé" en rouge
                if (text.contains("Occupé")) {
                    text = text.replace("Occupé",
                            "<html><font color='red'>Occupé</font></html>");
                } // Mettre "Disponible (actuel)" en bleu
                else if (text.contains("Disponible (actuel)")) {
                    text = text.replace("Disponible (actuel)",
                            "<html><font color='blue'>Disponible (actuel)</font></html>");
                } // Mettre "Disponible" en vert
                else if (text.contains("Disponible")) {
                    text = text.replace("Disponible",
                            "<html><font color='green'>Disponible</font></html>");
                }

                // Formatage général
                text = "<html>" + text.replace("|", "| <font color='black'>") + "</font></html>";
                setText(text);
            }

            return this;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        VehicReservationComboBox = new javax.swing.JComboBox<>();
        EmplacReservationComboBox = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        AjouterButtonRe = new javax.swing.JButton();
        SupprimerButtonRe = new javax.swing.JButton();
        ModifierButtonRe = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        EntreDateChooser = new com.toedter.calendar.JDateChooser();
        SortieDateChooser = new com.toedter.calendar.JDateChooser();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jButtonTicket = new javax.swing.JButton();

        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(102, 204, 255));

        VehicReservationComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        EmplacReservationComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        EmplacReservationComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EmplacReservationComboBoxActionPerformed(evt);
            }
        });

        jLabel1.setText("Vehicule");

        jLabel2.setText("Date Sortie");

        jLabel3.setText("Date entre");

        jLabel4.setText("Emplacement");

        AjouterButtonRe.setBackground(new java.awt.Color(0, 51, 255));
        AjouterButtonRe.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        AjouterButtonRe.setForeground(new java.awt.Color(255, 255, 255));
        AjouterButtonRe.setText("Ajouter");
        AjouterButtonRe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AjouterButtonReMouseClicked(evt);
            }
        });

        SupprimerButtonRe.setBackground(new java.awt.Color(255, 0, 0));
        SupprimerButtonRe.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        SupprimerButtonRe.setForeground(new java.awt.Color(255, 255, 255));
        SupprimerButtonRe.setText("Supprimer");
        SupprimerButtonRe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SupprimerButtonReMouseClicked(evt);
            }
        });

        ModifierButtonRe.setBackground(new java.awt.Color(0, 204, 0));
        ModifierButtonRe.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        ModifierButtonRe.setForeground(new java.awt.Color(255, 255, 255));
        ModifierButtonRe.setText("Modifier");
        ModifierButtonRe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ModifierButtonReMouseClicked(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        jLabel5.setText("RESERVATION");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(AjouterButtonRe, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)
                        .addComponent(ModifierButtonRe, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addComponent(SupprimerButtonRe, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel3))
                                .addGap(23, 23, 23)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(EntreDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(91, 91, 91)
                                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(VehicReservationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 315, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel4)
                                        .addGap(18, 18, 18)
                                        .addComponent(EmplacReservationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(0, 108, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(587, 587, 587)
                .addComponent(SortieDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(VehicReservationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel4)
                    .addComponent(EmplacReservationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(SortieDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(SupprimerButtonRe, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                            .addComponent(ModifierButtonRe, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(AjouterButtonRe, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(EntreDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel2.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jTable1.setFont(new java.awt.Font("Tahoma", 0, 13)); // NOI18N
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jTextField1KeyPressed(evt);
            }
        });

        jLabel6.setText("Recherche :");

        jButtonTicket.setText("Générer Ticket");
        jButtonTicket.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTicketActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 876, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jButtonTicket)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jButtonTicket)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 322, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel4.add(jPanel5, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 810, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 532, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void EmplacReservationComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EmplacReservationComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_EmplacReservationComboBoxActionPerformed

    public void rafraichirTableReservations() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Nouvelle structure des colonnes
        model.setColumnIdentifiers(new String[]{
            "ID",
            "Emplacement", // Fusion Code + Type
            "Propriétaire",
            "Véhicule", // Fusion Plaque + Type + Marque + Couleur
            "Date Entrée",
            "Date Sortie",
            "Statut"
        });

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            ReservationDAO reservationDAO = new ReservationDAO(conn);
            VehiculeDAO vehiculeDAO = new VehiculeDAO(conn);
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);
            ProprietaireDAO proprietaireDAO = new ProprietaireDAO(conn);

            List<Reservation> reservations = reservationDAO.getAll();

            for (Reservation r : reservations) {
                try {
                    // Récupération des données associées
                    Vehicule vehicule = vehiculeDAO.getById(r.getVehiculeId());
                    EmplacementParking emplacement = emplacementDAO.getById(r.getEmplacementId());
                    Proprietaire proprietaire = (vehicule != null)
                            ? proprietaireDAO.getProprietaire(vehicule.getProprietaireId()) : null;

                    // Formatage des informations combinées
                    String infoEmplacement = (emplacement != null)
                            ? String.format("%s (%s)", emplacement.getCodeEmplacement(), emplacement.getTypeEmplacement())
                            : "N/A";

                    String infoVehicule = (vehicule != null)
                            ? String.format("%s - %s %s %s",
                                    vehicule.getPlaque(),
                                    vehicule.getType(),
                                    vehicule.getMarque(),
                                    vehicule.getCouleur())
                            : "N/A";

                    String infoProprietaire = (proprietaire != null)
                            ? proprietaire.getNom() + " " + proprietaire.getPrenom() : "N/A";

                    // Ajout de la ligne au modèle
                    model.addRow(new Object[]{
                        r.getId(),
                        infoEmplacement,
                        infoProprietaire,
                        infoVehicule,
                        r.getDateEntree(),
                        (r.getDateSortie() != null) ? r.getDateSortie() : "-",
                        r.getStatut()
                    });

                } catch (Exception e) {
                    System.err.println("Erreur détails réservation ID: " + r.getId());
                    e.printStackTrace();

                    model.addRow(new Object[]{
                        r.getId(),
                        "Erreur",
                        "Erreur",
                        "Erreur",
                        r.getDateEntree(),
                        (r.getDateSortie() != null) ? r.getDateSortie() : "-",
                        r.getStatut()
                    });
                }
            }

            jTable1.setModel(model);

            // Configuration pour l'ajustement automatique des colonnes
            jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

            // Optionnel: ajustement intelligent après le chargement des données
            SwingUtilities.invokeLater(() -> {
                for (int column = 0; column < jTable1.getColumnCount(); column++) {
                    TableColumn tableColumn = jTable1.getColumnModel().getColumn(column);
                    int preferredWidth = tableColumn.getMinWidth();
                    int maxWidth = tableColumn.getMaxWidth();

                    for (int row = 0; row < jTable1.getRowCount(); row++) {
                        TableCellRenderer cellRenderer = jTable1.getCellRenderer(row, column);
                        Component c = jTable1.prepareRenderer(cellRenderer, row, column);
                        int width = c.getPreferredSize().width + jTable1.getIntercellSpacing().width;
                        preferredWidth = Math.max(preferredWidth, width);

                        // On ne dépasse pas la largeur max
                        if (preferredWidth >= maxWidth) {
                            preferredWidth = maxWidth;
                            break;
                        }
                    }

                    tableColumn.setPreferredWidth(preferredWidth);
                }
            });

            // Optionnel: rendre le texte multiligne
            jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JTextArea textArea = new JTextArea(value != null ? value.toString() : "");
                    textArea.setLineWrap(true);
                    textArea.setWrapStyleWord(true);
                    textArea.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

                    if (isSelected) {
                        textArea.setBackground(table.getSelectionBackground());
                        textArea.setForeground(table.getSelectionForeground());
                    } else {
                        textArea.setBackground(table.getBackground());
                        textArea.setForeground(table.getForeground());
                    }

                    return textArea;
                }
            });

            // Ajuster la hauteur des lignes pour le rendu multiligne
            jTable1.setRowHeight(30); // Hauteur de base
            jTable1.setRowMargin(4);  // Marge entre les lignes

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de connexion à la base de données: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void AjouterButtonReMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AjouterButtonReMouseClicked
        // Vérification des champs obligatoires
        if (VehicReservationComboBox.getSelectedItem() == null
                || EmplacReservationComboBox.getSelectedItem() == null
                || EntreDateChooser.getDate() == null) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Extraction des IDs
            String selectedVehicule = (String) VehicReservationComboBox.getSelectedItem();
            int vehiculeId = Integer.parseInt(selectedVehicule.split("\\|")[0]);
            int emplacementId = Integer.parseInt(
                    ((String) EmplacReservationComboBox.getSelectedItem()).split("\\|")[0]);

            // Vérification si le véhicule est déjà réservé
            if (selectedVehicule.contains("[RÉSERVÉ]")) {
                JOptionPane.showMessageDialog(this,
                        "Ce véhicule est déjà réservé! Veuillez en choisir un autre.",
                        "Véhicule indisponible",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Vérification disponibilité emplacement
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO();
            if (!emplacementDAO.estDisponible(emplacementId)) {
                JOptionPane.showMessageDialog(this,
                        "Cet emplacement est déjà réservé! Veuillez en choisir un autre.",
                        "Emplacement occupé",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // CORRECTION ICI : Obtenir la date avec l'heure actuelle
            Date dateSelectionnee = EntreDateChooser.getDate();
            Date dateEntreeAvecHeure;

            if (dateSelectionnee != null) {
                // Créer un Calendar pour la date sélectionnée
                java.util.Calendar calEntree = java.util.Calendar.getInstance();
                calEntree.setTime(dateSelectionnee);

                // Obtenir l'heure actuelle
                java.util.Calendar calNow = java.util.Calendar.getInstance();

                // Combiner la date sélectionnée avec l'heure actuelle
                calEntree.set(java.util.Calendar.HOUR_OF_DAY, calNow.get(java.util.Calendar.HOUR_OF_DAY));
                calEntree.set(java.util.Calendar.MINUTE, calNow.get(java.util.Calendar.MINUTE));
                calEntree.set(java.util.Calendar.SECOND, calNow.get(java.util.Calendar.SECOND));
                calEntree.set(java.util.Calendar.MILLISECOND, 0);

                dateEntreeAvecHeure = calEntree.getTime();
            } else {
                // Si pas de date sélectionnée, utiliser la date/heure actuelle
                dateEntreeAvecHeure = new Date();
            }

            // Gestion de la date de sortie (optionnelle)
            Date dateSortie = null;
            if (SortieDateChooser.getDate() != null) {
                Date dateSortieSelectionnee = SortieDateChooser.getDate();
                java.util.Calendar calSortie = java.util.Calendar.getInstance();
                calSortie.setTime(dateSortieSelectionnee);

                // Si l'heure n'est pas définie, mettre minuit par défaut
                if (calSortie.get(java.util.Calendar.HOUR_OF_DAY) == 0
                        && calSortie.get(java.util.Calendar.MINUTE) == 0) {
                    calSortie.set(java.util.Calendar.HOUR_OF_DAY, 23);
                    calSortie.set(java.util.Calendar.MINUTE, 59);
                    calSortie.set(java.util.Calendar.SECOND, 59);
                }

                dateSortie = calSortie.getTime();
            }

            // Création de la réservation
            Reservation nouvelleReservation = new Reservation();
            nouvelleReservation.setVehiculeId(vehiculeId);
            nouvelleReservation.setEmplacementId(emplacementId);
            nouvelleReservation.setDateEntree(dateEntreeAvecHeure);
            nouvelleReservation.setDateSortie(dateSortie);
            nouvelleReservation.setStatut("en cours");

            // Transaction: Réservation + Mise à jour emplacement
            Connection conn = DatabaseConnection.getConnection();
            try {
                conn.setAutoCommit(false); // Démarrer transaction

                // 1. Ajouter la réservation
                ReservationDAO reservationDAO = new ReservationDAO(conn);
                boolean reservationOk = reservationDAO.ajouter(nouvelleReservation);

                // 2. Marquer l'emplacement comme occupé
                boolean occupationOk = emplacementDAO.occuperEmplacement(emplacementId);

                if (reservationOk && occupationOk) {
                    conn.commit(); // Valider la transaction

                    // CORRECTION: Récupérer l'ID généré
                    int nouvelleReservationId = nouvelleReservation.getId(); // Assurez-vous que votre DAO set l'ID

                    // Si l'ID n'est pas set, récupérez la dernière réservation
                    if (nouvelleReservationId == 0) {
                        // Récupérer la dernière réservation ajoutée
                        List<Reservation> reservations = reservationDAO.getAll();
                        if (!reservations.isEmpty()) {
                            nouvelleReservation = reservations.get(reservations.size() - 1);
                            nouvelleReservationId = nouvelleReservation.getId();
                        }
                    }

                    // Générer le ticket PDF
                    String cheminTicket = TicketPDFGenerator.genererTicket(nouvelleReservation);

                    JOptionPane.showMessageDialog(this,
                            "Réservation effectuée avec succès!\n"
                            + "Date d'entrée: " + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(dateEntreeAvecHeure)
                            + "\nTicket #" + nouvelleReservationId + " généré",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Proposer d'ouvrir/imprimer le ticket
                    if (cheminTicket != null) {
                        int choix = JOptionPane.showConfirmDialog(this,
                                "Voulez-vous ouvrir/imprimer le ticket maintenant?",
                                "Ticket Généré",
                                JOptionPane.YES_NO_OPTION);

                        if (choix == JOptionPane.YES_OPTION) {
                            TicketPDFGenerator.ouvrirTicket(cheminTicket);
                        }
                    }

                    // Rafraîchir l'interface
                    EntreDateChooser.setDate(null);
                    SortieDateChooser.setDate(null);
                    chargerDonneesCombobox();
                    rafraichirTableReservations();
                } else {
                    conn.rollback(); // Annuler en cas d'échec
                    JOptionPane.showMessageDialog(this,
                            "Erreur lors de la réservation",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true); // Rétablir l'auto-commit
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_AjouterButtonReMouseClicked

    private void ModifierButtonReMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ModifierButtonReMouseClicked
        // Vérifier qu'une réservation est bien sélectionnée pour modification
        Integer reservationId = (Integer) ModifierButtonRe.getClientProperty("reservationId");
        if (reservationId == null) {
            JOptionPane.showMessageDialog(this,
                    "Aucune réservation sélectionnée pour modification",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Vérification des champs obligatoires
        if (VehicReservationComboBox.getSelectedItem() == null
                || EmplacReservationComboBox.getSelectedItem() == null
                || EntreDateChooser.getDate() == null) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Extraction des IDs
            int emplacementId = Integer.parseInt(
                    ((String) EmplacReservationComboBox.getSelectedItem()).split("\\|")[0]);
            int vehiculeId = Integer.parseInt(
                    ((String) VehicReservationComboBox.getSelectedItem()).split("\\|")[0]);

            // Vérification si le véhicule est déjà réservé (sauf s'il s'agit du même véhicule)
            String selectedVehicule = (String) VehicReservationComboBox.getSelectedItem();
            if (selectedVehicule.contains("[RÉSERVÉ]")) {
                // Vérifier si c'est le même véhicule que celui déjà réservé
                ReservationDAO reservationDAO = new ReservationDAO();
                Reservation ancienneReservation = reservationDAO.getById(reservationId);

                if (ancienneReservation == null || ancienneReservation.getVehiculeId() != vehiculeId) {
                    JOptionPane.showMessageDialog(this,
                            "Ce véhicule est déjà réservé! Veuillez en choisir un autre.",
                            "Véhicule indisponible",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // Transaction: Modification + Mise à jour emplacement si nécessaire
            Connection conn = DatabaseConnection.getConnection();
            try {
                conn.setAutoCommit(false);

                ReservationDAO reservationDAO = new ReservationDAO(conn);
                EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);

                // 1. Récupérer l'ancienne réservation pour vérifier les changements
                Reservation ancienneReservation = reservationDAO.getById(reservationId);

                if (ancienneReservation == null) {
                    JOptionPane.showMessageDialog(this,
                            "La réservation sélectionnée n'existe plus",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. Vérifier si l'emplacement a changé
                boolean emplacementChange = ancienneReservation.getEmplacementId() != emplacementId;

                if (emplacementChange) {
                    // Vérifier si le nouvel emplacement est disponible
                    EmplacementParking nouvelEmplacement = emplacementDAO.getById(emplacementId);

                    if (nouvelEmplacement == null) {
                        JOptionPane.showMessageDialog(this,
                                "L'emplacement sélectionné n'existe pas",
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE);
                        conn.rollback();
                        return;
                    }

                    if (!nouvelEmplacement.isDisponible()) {
                        JOptionPane.showMessageDialog(this,
                                "Le nouvel emplacement est déjà occupé! Veuillez en choisir un autre.",
                                "Emplacement indisponible",
                                JOptionPane.WARNING_MESSAGE);
                        conn.rollback();
                        return;
                    }

                    // Libérer l'ancien emplacement
                    boolean liberationOk = emplacementDAO.libererEmplacement(ancienneReservation.getEmplacementId());
                    if (!liberationOk) {
                        JOptionPane.showMessageDialog(this,
                                "Erreur lors de la libération de l'ancien emplacement",
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE);
                        conn.rollback();
                        return;
                    }

                    // Occuper le nouvel emplacement
                    boolean occupationOk = emplacementDAO.occuperEmplacement(emplacementId);
                    if (!occupationOk) {
                        // Essayer de remettre l'ancien emplacement comme occupé
                        emplacementDAO.occuperEmplacement(ancienneReservation.getEmplacementId());
                        JOptionPane.showMessageDialog(this,
                                "Erreur lors de l'occupation du nouvel emplacement",
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE);
                        conn.rollback();
                        return;
                    }
                }

                // 3. Création de l'objet Reservation avec les modifications
                Reservation reservationModifiee = new Reservation();
                reservationModifiee.setId(reservationId);
                reservationModifiee.setVehiculeId(vehiculeId);
                reservationModifiee.setEmplacementId(emplacementId);
                reservationModifiee.setDateEntree(EntreDateChooser.getDate());
                reservationModifiee.setDateSortie(SortieDateChooser.getDate());
                reservationModifiee.setStatut("en cours");

                // 4. Modifier la réservation
                boolean modificationOk = reservationDAO.modifier(reservationModifiee);

                if (modificationOk) {
                    conn.commit();
                    JOptionPane.showMessageDialog(this,
                            "Réservation modifiée avec succès!"
                            + (emplacementChange ? "\nEmplacement changé et mis à jour." : ""),
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Réinitialiser l'interface
                    EntreDateChooser.setDate(null);
                    SortieDateChooser.setDate(null);
                    ModifierButtonRe.putClientProperty("reservationId", null);
                    AjouterButtonRe.setEnabled(true);

                    // Rafraîchir les données
                    rafraichirTableReservations();
                    chargerDonneesCombobox();
                } else {
                    conn.rollback();
                    // Si l'emplacement a été changé, essayer de restaurer l'ancien état
                    if (emplacementChange) {
                        emplacementDAO.libererEmplacement(emplacementId);
                        emplacementDAO.occuperEmplacement(ancienneReservation.getEmplacementId());
                    }
                    JOptionPane.showMessageDialog(this,
                            "Échec de la modification de la réservation",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_ModifierButtonReMouseClicked

    private void SupprimerButtonReMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SupprimerButtonReMouseClicked
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une réservation à supprimer",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Demander confirmation
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer cette réservation?\n"
                + "Cela libérera l'emplacement associé.",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Récupérer l'ID de la réservation sélectionnée
        int reservationId = (int) jTable1.getValueAt(selectedRow, 0);

        try {
            Connection conn = DatabaseConnection.getConnection();
            try {
                conn.setAutoCommit(false); // Démarrer transaction

                // 1. Récupérer la réservation pour obtenir l'emplacement
                ReservationDAO reservationDAO = new ReservationDAO(conn);
                Reservation reservation = reservationDAO.getById(reservationId);

                if (reservation == null) {
                    JOptionPane.showMessageDialog(this,
                            "La réservation sélectionnée n'existe plus",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    rafraichirTableReservations();
                    return;
                }

                // 2. Libérer l'emplacement (même si la réservation est terminée)
                EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);
                boolean liberationOk = emplacementDAO.libererEmplacement(reservation.getEmplacementId());

                // 3. Supprimer la réservation
                boolean suppressionOk = reservationDAO.supprimer(reservationId);

                if (liberationOk && suppressionOk) {
                    conn.commit(); // Valider la transaction
                    JOptionPane.showMessageDialog(this,
                            "Réservation supprimée et emplacement libéré avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Rafraîchir les données
                    rafraichirTableReservations();
                    chargerDonneesCombobox();
                } else {
                    conn.rollback(); // Annuler en cas d'échec
                    JOptionPane.showMessageDialog(this,
                            "Échec de la suppression ou de la libération de l'emplacement",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }
            } finally {
                conn.setAutoCommit(true); // Rétablir l'auto-commit
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_SupprimerButtonReMouseClicked

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        lancerRechercheReservations();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextField1KeyPressed
        // Recherche en temps réel (alternative au DocumentListener)
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) { // On exclut Entrée déjà géré par ActionPerformed
            executerRechercheAvecDelai();
        }
    }//GEN-LAST:event_jTextField1KeyPressed

    private void jButtonTicketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTicketActionPerformed

        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une réservation",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int reservationId = (int) jTable1.getValueAt(selectedRow, 0);
            ReservationDAO reservationDAO = new ReservationDAO();
            Reservation reservation = reservationDAO.getById(reservationId);

            if (reservation != null) {
                // Demander à l'utilisateur où sauvegarder le ticket
                javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
                fileChooser.setDialogTitle("Sauvegarder le ticket");

                // Créer un nom de fichier par défaut
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss");
                String defaultName = "Ticket_Reservation_" + reservationId + "_" + sdf.format(new Date()) + ".pdf";
                fileChooser.setSelectedFile(new java.io.File(defaultName));

                // Filtrer pour les fichiers PDF seulement
                javax.swing.filechooser.FileNameExtensionFilter filter
                        = new javax.swing.filechooser.FileNameExtensionFilter("Fichiers PDF (*.pdf)", "pdf");
                fileChooser.setFileFilter(filter);

                int result = fileChooser.showSaveDialog(this);

                if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
                    java.io.File selectedFile = fileChooser.getSelectedFile();
                    String cheminComplet = selectedFile.getAbsolutePath();

                    // S'assurer que le fichier a l'extension .pdf
                    if (!cheminComplet.toLowerCase().endsWith(".pdf")) {
                        cheminComplet += ".pdf";
                    }

                    // Vérifier si le fichier existe déjà
                    java.io.File fichier = new java.io.File(cheminComplet);
                    if (fichier.exists()) {
                        int confirm = JOptionPane.showConfirmDialog(this,
                                "Le fichier existe déjà.\nVoulez-vous le remplacer?",
                                "Fichier existant",
                                JOptionPane.YES_NO_OPTION);

                        if (confirm != JOptionPane.YES_OPTION) {
                            return;
                        }
                    }

                    // Afficher un message d'attente
                    JOptionPane.showMessageDialog(this,
                            "Génération du ticket en cours...",
                            "Veuillez patienter",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Appeler la méthode générerTicketAvecChemin de votre classe
                    String cheminTicket = TicketPDFGenerator.genererTicketAvecChemin(reservation, cheminComplet);

                    if (cheminTicket != null) {
                        int choix = JOptionPane.showConfirmDialog(this,
                                "Ticket généré avec succès!\n"
                                + "Emplacement: " + new java.io.File(cheminTicket).getParent() + "\n"
                                + "Fichier: " + new java.io.File(cheminTicket).getName() + "\n\n"
                                + "Voulez-vous ouvrir le ticket maintenant?",
                                "Ticket Généré",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE);

                        if (choix == JOptionPane.YES_OPTION) {
                            // Ouvrir le ticket avec la méthode ouvrirTicket de votre classe
                            TicketPDFGenerator.ouvrirTicket(cheminTicket);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Erreur lors de la génération du ticket",
                                "Erreur",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Génération du ticket annulée",
                            "Annulé",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Réservation non trouvée (ID: " + reservationId + ")",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la génération du ticket: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_jButtonTicketActionPerformed

// Timer pour éviter les recherches trop fréquentes
    private Timer rechercheTimer = new Timer(300, e -> lancerRechercheReservations());

    {
        rechercheTimer.setRepeats(false);
    }

    private void executerRechercheAvecDelai() {
        rechercheTimer.restart();
    }

// Méthode principale de recherche
    private void lancerRechercheReservations() {
        String texteRecherche = jTextField1.getText().trim();

        try {
            ReservationDAO reservationDAO = new ReservationDAO();
            List<Reservation> resultats;

            if (texteRecherche.isEmpty()) {
                resultats = reservationDAO.getAll();
            } else {
                resultats = reservationDAO.rechercher(texteRecherche);

                // Afficher message si aucun résultat
                if (resultats.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Aucune réservation trouvée pour : \"" + texteRecherche + "\"",
                            "Aucun résultat",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

            afficherResultatsRechercheReservations(resultats);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la recherche: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherResultatsRechercheReservations(List<Reservation> reservations) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.setColumnIdentifiers(new String[]{
            "ID",
            "Emplacement",
            "Propriétaire",
            "Véhicule",
            "Date Entrée",
            "Date Sortie",
            "Statut"
        });

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            VehiculeDAO vehiculeDAO = new VehiculeDAO(conn);
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);
            ProprietaireDAO proprietaireDAO = new ProprietaireDAO(conn);

            for (Reservation r : reservations) {
                try {
                    // Récupération des données associées
                    Vehicule vehicule = vehiculeDAO.getById(r.getVehiculeId());
                    EmplacementParking emplacement = emplacementDAO.getById(r.getEmplacementId());
                    Proprietaire proprietaire = (vehicule != null)
                            ? proprietaireDAO.getProprietaire(vehicule.getProprietaireId()) : null;

                    // Formatage des informations combinées
                    String infoEmplacement = (emplacement != null)
                            ? String.format("%s (%s)", emplacement.getCodeEmplacement(), emplacement.getTypeEmplacement())
                            : "N/A";

                    String infoVehicule = (vehicule != null)
                            ? String.format("%s - %s %s %s",
                                    vehicule.getPlaque(),
                                    vehicule.getType(),
                                    vehicule.getMarque(),
                                    vehicule.getCouleur())
                            : "N/A";

                    String infoProprietaire = (proprietaire != null)
                            ? proprietaire.getNom() + " " + proprietaire.getPrenom() : "N/A";

                    // Ajout de la ligne au modèle
                    model.addRow(new Object[]{
                        r.getId(),
                        infoEmplacement,
                        infoProprietaire,
                        infoVehicule,
                        r.getDateEntree(),
                        (r.getDateSortie() != null) ? r.getDateSortie() : "-",
                        r.getStatut()
                    });

                } catch (Exception e) {
                    System.err.println("Erreur détails réservation ID: " + r.getId());
                    e.printStackTrace();

                    model.addRow(new Object[]{
                        r.getId(),
                        "Erreur",
                        "Erreur",
                        "Erreur",
                        r.getDateEntree(),
                        (r.getDateSortie() != null) ? r.getDateSortie() : "-",
                        r.getStatut()
                    });
                }
            }

            jTable1.setModel(model);
//        configurerTableRendu(jTable1);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de connexion à la base de données: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AjouterButtonRe;
    private javax.swing.JComboBox<String> EmplacReservationComboBox;
    private com.toedter.calendar.JDateChooser EntreDateChooser;
    private javax.swing.JButton ModifierButtonRe;
    private com.toedter.calendar.JDateChooser SortieDateChooser;
    private javax.swing.JButton SupprimerButtonRe;
    private javax.swing.JComboBox<String> VehicReservationComboBox;
    private javax.swing.JButton jButtonTicket;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
