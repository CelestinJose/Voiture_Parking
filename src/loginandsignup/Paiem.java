/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package loginandsignup;

import dao.DatabaseConnection;
import dao.EmplacementParkingDAO;
import dao.Paiement;
import dao.PaiementDAO;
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
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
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
public class Paiem extends javax.swing.JPanel {

    /**
     * Creates new form Paiem
     */
    public Paiem() {
        initComponents();
        initialiserComboBox();
        rafraichirTablePaiements();
        ModifierButtonPai.setEnabled(false);
        SupprimerButtonPai.setEnabled(false);

        // Ajouter un écouteur pour activer/désactiver les boutons selon la sélection
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            boolean ligneSelectionnee = jTable1.getSelectedRow() != -1;
            ModifierButtonPai.setEnabled(ligneSelectionnee);
            SupprimerButtonPai.setEnabled(ligneSelectionnee);
        });
    }

    private void chargerPaiementDansFormulaire(int idPaiement) {
        try {
            PaiementDAO paiementDAO = new PaiementDAO();
            Paiement paiement = paiementDAO.getById(idPaiement);

            if (paiement != null) {
                // Remplir les champs avec les données du paiement
                MontantTextField.setText(String.valueOf(paiement.getMontant()));
                DatePaimentDateChooser.setDate(paiement.getDatePaiement());

                // Sélectionner le mode de paiement dans le combobox
                ModePaiementComboBox.setSelectedItem(paiement.getModePaiement());

                // Sélectionner la réservation dans le combobox
                String rechercheReservation = paiement.getReservationId() + "|";
                for (int i = 0; i < PaiementReservationComboBox.getItemCount(); i++) {
                    if (PaiementReservationComboBox.getItemAt(i).startsWith(rechercheReservation)) {
                        PaiementReservationComboBox.setSelectedIndex(i);
                        break;
                    }
                }

                // Activer les boutons Modifier/Supprimer
                ModifierButtonPai.setEnabled(true);
                SupprimerButtonPai.setEnabled(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement du paiement: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initialiserComboBox() {
        // Initialiser le ComboBox des modes de paiement
        ModePaiementComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
            "espece",
            "mobile money",}));

        // Initialiser le ComboBox des réservations
        chargerReservationsDansComboBox();
    }

    public void chargerReservationsDansComboBox() {
        try {
            ReservationDAO reservationDAO = new ReservationDAO();
            PaiementDAO paiementDAO = new PaiementDAO();
            VehiculeDAO vehiculeDAO = new VehiculeDAO();
            ProprietaireDAO proprietaireDAO = new ProprietaireDAO();

            // Récupérer toutes les réservations
            List<Reservation> reservations = reservationDAO.getAll();
            // Récupérer les réservations déjà payées
            List<Integer> reservationsPayees = paiementDAO.getReservationsPayees();

            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

            // Ajouter une option vide par défaut
            model.addElement("0| -- Sélectionner une réservation --");

            for (Reservation r : reservations) {
                // Vérifier si la réservation est déjà payée
                if (reservationsPayees.contains(r.getId())) {
                    // Si elle est payée, NE PAS l'ajouter au ComboBox
                    continue;
                }

                // Vérifier aussi si la réservation est terminée
                if ("terminée".equals(r.getStatut())) {
                    continue; // Ne pas afficher les réservations terminées
                }

                // Récupérer les détails du véhicule
                Vehicule v = vehiculeDAO.getById(r.getVehiculeId());
                // Récupérer les détails du propriétaire
                Proprietaire p = proprietaireDAO.getProprietaire(v.getProprietaireId());

                String nomProprietaire = (p != null) ? p.getNom() + " " + p.getPrenom() : "Propriétaire inconnu";
                String infoVehicule = (v != null) ? v.getMarque() + " " + v.getPlaque() : "Véhicule inconnu";

                // Pour les réservations non payées, pas de "(déjà payé)"
                model.addElement(r.getId() + "| Réservation #" + r.getId() + " - "
                        + nomProprietaire + " (" + infoVehicule + ")");
            }

            // Si aucune réservation non payée n'est disponible
            if (model.getSize() == 1) { // Seulement l'option par défaut
                model.addElement("0| Aucune réservation à payer");
            }

            PaiementReservationComboBox.setModel(model);
            // Appliquer le renderer personnalisé
            PaiementReservationComboBox.setRenderer(new ReservationComboBoxRenderer());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des réservations: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    class ReservationComboBoxRenderer extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value != null) {
                String text = value.toString();
                // Mettre "déjà payé" en rouge
                if (text.contains("(déjà payé)")) {
                    text = text.replace("(déjà payé)",
                            "<html><font color='green'>(déjà payé)</font></html>");
                }
                // Mettre le reste du texte en noir pour une meilleure lisibilité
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
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        MontantTextField = new javax.swing.JTextField();
        PaiementReservationComboBox = new javax.swing.JComboBox<>();
        ModifierButtonPai = new javax.swing.JButton();
        SupprimerButtonPai = new javax.swing.JButton();
        AjouterButtonPai = new javax.swing.JButton();
        ModePaiementComboBox = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        DatePaimentDateChooser = new com.toedter.calendar.JDateChooser();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        RecherchePaiemTextField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();

        jPanel2.setBackground(new java.awt.Color(102, 204, 255));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(153, 204, 255));

        jLabel1.setText("Date");

        jLabel2.setText("Reservation");

        jLabel3.setText("Montant (Ar)");

        jLabel5.setText("Mode");

        MontantTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MontantTextFieldActionPerformed(evt);
            }
        });

        PaiementReservationComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        ModifierButtonPai.setBackground(new java.awt.Color(0, 204, 0));
        ModifierButtonPai.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        ModifierButtonPai.setForeground(new java.awt.Color(255, 255, 255));
        ModifierButtonPai.setText("Modifier");
        ModifierButtonPai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ModifierButtonPaiMouseClicked(evt);
            }
        });
        ModifierButtonPai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ModifierButtonPaiActionPerformed(evt);
            }
        });

        SupprimerButtonPai.setBackground(new java.awt.Color(255, 0, 0));
        SupprimerButtonPai.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        SupprimerButtonPai.setForeground(new java.awt.Color(255, 255, 255));
        SupprimerButtonPai.setText("Supprimer");
        SupprimerButtonPai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SupprimerButtonPaiMouseClicked(evt);
            }
        });
        SupprimerButtonPai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SupprimerButtonPaiActionPerformed(evt);
            }
        });

        AjouterButtonPai.setBackground(new java.awt.Color(0, 0, 255));
        AjouterButtonPai.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        AjouterButtonPai.setForeground(new java.awt.Color(255, 255, 255));
        AjouterButtonPai.setText("Payer");
        AjouterButtonPai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                AjouterButtonPaiMouseClicked(evt);
            }
        });
        AjouterButtonPai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AjouterButtonPaiActionPerformed(evt);
            }
        });

        ModePaiementComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        ModePaiementComboBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ModePaiementComboBoxActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        jLabel4.setText("PAIEMENT");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(PaiementReservationComboBox, 0, 295, Short.MAX_VALUE)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(DatePaimentDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addComponent(AjouterButtonPai, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(34, 34, 34)
                                .addComponent(ModifierButtonPai, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(36, 36, 36)
                                .addComponent(SupprimerButtonPai, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap())
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(MontantTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(22, 22, 22)
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(ModePaiementComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(22, 22, 22))))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addGap(13, 13, 13)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(PaiementReservationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(MontantTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel3)
                        .addComponent(jLabel5)
                        .addComponent(ModePaiementComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 7, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(SupprimerButtonPai, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(AjouterButtonPai, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(ModifierButtonPai, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(DatePaimentDateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel2.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel3.setLayout(new java.awt.BorderLayout());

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

        RecherchePaiemTextField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RecherchePaiemTextFieldActionPerformed(evt);
            }
        });
        RecherchePaiemTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RecherchePaiemTextFieldKeyPressed(evt);
            }
        });

        jLabel6.setText("Recherche :");

        jButton1.setText("PDF");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 816, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(RecherchePaiemTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(RecherchePaiemTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 337, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(jPanel5, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 753, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 511, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void MontantTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MontantTextFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MontantTextFieldActionPerformed

    private void AjouterButtonPaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AjouterButtonPaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_AjouterButtonPaiActionPerformed

    private void SupprimerButtonPaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SupprimerButtonPaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SupprimerButtonPaiActionPerformed
    public void rafraichirTablePaiements() {
        try {
            PaiementDAO paiementDAO = new PaiementDAO();
            ReservationDAO reservationDAO = new ReservationDAO();
            List<Paiement> paiements = paiementDAO.getAll();

            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            model.setColumnIdentifiers(new String[]{"ID", "Réservation (Propriétaire - Véhicule)", "Montant", "Date", "Mode", "Statut"});

            for (Paiement p : paiements) {
                String reservationDetails = reservationDAO.getReservationDetails(p.getReservationId());

                model.addRow(new Object[]{
                    p.getId(),
                    reservationDetails,
                    String.format("%.2f Ar", p.getMontant()),
                    p.getDatePaiement(),
                    p.getModePaiement(),
                    p.getStatut()
                });
            }

            jTable1.setModel(model);
            configurerTableRendu(jTable1);

            // Écouteur de sélection
            jTable1.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() != -1) {
                    int idPaiement = (int) jTable1.getValueAt(jTable1.getSelectedRow(), 0);
                    chargerPaiementDansFormulaire(idPaiement);
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du rafraîchissement: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void configurerTableRendu(JTable table) {
        // Configuration pour l'ajustement automatique des colonnes
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Ajustement intelligent après le chargement des données
        SwingUtilities.invokeLater(() -> {
            for (int column = 0; column < table.getColumnCount(); column++) {
                TableColumn tableColumn = table.getColumnModel().getColumn(column);
                int preferredWidth = tableColumn.getMinWidth();
                int maxWidth = tableColumn.getMaxWidth();

                for (int row = 0; row < table.getRowCount(); row++) {
                    TableCellRenderer cellRenderer = table.getCellRenderer(row, column);
                    Component c = table.prepareRenderer(cellRenderer, row, column);
                    int width = c.getPreferredSize().width + table.getIntercellSpacing().width;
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

        // Rendre le texte multiligne
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        // Ajuster la hauteur des lignes
        table.setRowHeight(30); // Hauteur de base
        table.setRowMargin(4);  // Marge entre les lignes
    }

    private void AjouterButtonPaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_AjouterButtonPaiMouseClicked
        // Validation des champs obligatoires
        if (PaiementReservationComboBox.getSelectedItem() == null
                || MontantTextField.getText().trim().isEmpty()
                || DatePaimentDateChooser.getDate() == null
                || ModePaiementComboBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Démarrer la transaction

            // Récupération des valeurs du formulaire
            String reservationStr = (String) PaiementReservationComboBox.getSelectedItem();
            int reservationId = Integer.parseInt(reservationStr.split("\\|")[0].trim());

            if (reservationStr.contains("(déjà payé)")) {
                JOptionPane.showMessageDialog(this,
                        "Cette réservation a déjà été payée!",
                        "Paiement existant",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            double montant = Double.parseDouble(MontantTextField.getText());
            Date datePaiement = DatePaimentDateChooser.getDate();
            String modePaiement = (String) ModePaiementComboBox.getSelectedItem();

            // Validation du montant
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Le montant doit être supérieur à 0",
                        "Montant invalide",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 1. Création de l'objet Paiement
            Paiement nouveauPaiement = new Paiement();
            nouveauPaiement.setReservationId(reservationId);
            nouveauPaiement.setMontant(montant);
            nouveauPaiement.setDatePaiement(datePaiement);
            nouveauPaiement.setModePaiement(modePaiement);
            nouveauPaiement.setStatut("payé");

            // 2. Enregistrement du paiement
            PaiementDAO paiementDAO = new PaiementDAO(conn);
            boolean paiementSuccess = paiementDAO.ajouter(nouveauPaiement);

            if (!paiementSuccess) {
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de l'enregistrement du paiement",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Mise à jour de la réservation et de l'emplacement
            ReservationDAO reservationDAO = new ReservationDAO(conn);
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);

            Reservation reservation = reservationDAO.getById(reservationId);

            if (reservation == null) {
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "La réservation associée n'existe pas",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Mettre à jour la date de sortie et le statut de la réservation
            Date dateSortieActuelle = new Date(); // Heure système actuelle

            // Mettre à jour la date de sortie et le statut de la réservation
            reservation.setDateSortie(dateSortieActuelle);
            reservation.setStatut("terminée");

            boolean reservationSuccess = reservationDAO.modifier(reservation);

            if (!reservationSuccess) {
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la mise à jour de la réservation",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Mettre à jour la disponibilité de l'emplacement
            int emplacementId = reservation.getEmplacementId();
            boolean liberationSuccess = emplacementDAO.libererEmplacement(emplacementId);

            if (!liberationSuccess) {
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la libération de l'emplacement",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Tout s'est bien passé, on valide la transaction
            conn.commit();

            // Générer la facture PDF
            genererEtOuvrirFacture(nouveauPaiement);

            JOptionPane.showMessageDialog(this,
                    "Paiement enregistré, réservation terminée et emplacement libéré avec succès!\n"
                    + "Facture générée dans le dossier 'factures'",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

            JOptionPane.showMessageDialog(this,
                    "Paiement enregistré, réservation terminée et emplacement libéré avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

            // Réinitialisation du formulaire
            MontantTextField.setText("");
            DatePaimentDateChooser.setDate(null);

            // Rafraîchissement des données
            rafraichirTablePaiements();
            chargerReservationsDansComboBox();

        } catch (NumberFormatException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Le montant doit être un nombre valide",
                    "Format invalide",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Erreur: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_AjouterButtonPaiMouseClicked

    private void ModifierButtonPaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ModifierButtonPaiMouseClicked
        // Vérifier si une ligne est sélectionnée dans le tableau
        int ligneSelectionnee = jTable1.getSelectedRow();

        if (ligneSelectionnee == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un paiement à modifier",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Récupérer l'ID du paiement sélectionné
        int idPaiement = (int) jTable1.getValueAt(ligneSelectionnee, 0);

        // Validation des champs obligatoires
        if (MontantTextField.getText().trim().isEmpty()
                || DatePaimentDateChooser.getDate() == null
                || ModePaiementComboBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Démarrer une transaction

            // Récupération de la réservation ID à partir du paiement existant
            PaiementDAO paiementDAO = new PaiementDAO(conn);
            Paiement paiementExistant = paiementDAO.getById(idPaiement);

            if (paiementExistant == null) {
                JOptionPane.showMessageDialog(this,
                        "Paiement introuvable",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // NE PAS modifier l'ID de réservation - conserver celui qui existe déjà
            int idReservation = paiementExistant.getReservationId();

            double montant = Double.parseDouble(MontantTextField.getText());
            Date datePaiement = DatePaimentDateChooser.getDate();
            String modePaiement = (String) ModePaiementComboBox.getSelectedItem();

            // Validation du montant
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Le montant doit être supérieur à 0",
                        "Montant invalide",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Création de l'objet Paiement mis à jour
            Paiement paiementModifie = new Paiement();
            paiementModifie.setId(idPaiement);
            paiementModifie.setReservationId(idReservation);  // Conserver l'ID original
            paiementModifie.setMontant(montant);
            paiementModifie.setDatePaiement(datePaiement);
            paiementModifie.setModePaiement(modePaiement);
            paiementModifie.setStatut("payé"); // Conserver le statut

            // Mise à jour dans la base de données
            boolean succes = paiementDAO.modifier(paiementModifie);

            if (succes) {
                conn.commit(); // Valider la transaction
                JOptionPane.showMessageDialog(this,
                        "Paiement modifié avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);

                // Rafraîchir les données
                rafraichirTablePaiements();
            } else {
                conn.rollback();
                JOptionPane.showMessageDialog(this,
                        "Échec de la modification du paiement",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Le montant doit être un nombre valide",
                    "Format invalide",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la modification: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_ModifierButtonPaiMouseClicked

    private void SupprimerButtonPaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SupprimerButtonPaiMouseClicked

        // Vérifier la sélection
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un paiement à supprimer",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Demander confirmation
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce paiement?\n"
                + "ID: " + jTable1.getValueAt(selectedRow, 0) + "\n"
                + "Montant: " + jTable1.getValueAt(selectedRow, 2),
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Récupérer l'ID du paiement sélectionné
        int paiementId = (int) jTable1.getValueAt(selectedRow, 0);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Démarrer transaction

            PaiementDAO paiementDAO = new PaiementDAO(conn);

            // 1. Supprimer le paiement
            boolean suppressionOk = paiementDAO.supprimer(paiementId);

            if (suppressionOk) {
                conn.commit(); // Valider la transaction
                JOptionPane.showMessageDialog(this,
                        "Paiement supprimé avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);

                // Rafraîchir les données
                rafraichirTablePaiements();

                // Réinitialiser le formulaire
                MontantTextField.setText("");
                DatePaimentDateChooser.setDate(null);

                // Désactiver les boutons
                ModifierButtonPai.setEnabled(false);
                SupprimerButtonPai.setEnabled(false);
            } else {
                conn.rollback(); // Annuler en cas d'échec
                JOptionPane.showMessageDialog(this,
                        "Échec de la suppression du paiement",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Annuler en cas d'exception
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la suppression: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_SupprimerButtonPaiMouseClicked

    private void RecherchePaiemTextFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RecherchePaiemTextFieldActionPerformed
        // Recherche lorsqu'on appuie sur Entrée
        lancerRecherchePaiements();
    }//GEN-LAST:event_RecherchePaiemTextFieldActionPerformed

    private void RecherchePaiemTextFieldKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RecherchePaiemTextFieldKeyPressed
        // Recherche en temps réel (alternative au DocumentListener)
        if (evt.getKeyCode() != KeyEvent.VK_ENTER) { // On exclut Entrée déjà géré par ActionPerformed
            executerRechercheAvecDelai();
        }
    }//GEN-LAST:event_RecherchePaiemTextFieldKeyPressed

    private void ModePaiementComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ModePaiementComboBoxActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ModePaiementComboBoxActionPerformed

    private void ModifierButtonPaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ModifierButtonPaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ModifierButtonPaiActionPerformed
    private void genererEtOuvrirFacture(Paiement paiement) {
        String cheminFacture = FacturePDFGenerator.genererFacture(paiement);
        if (cheminFacture != null) {
            int choix = JOptionPane.showConfirmDialog(this,
                    "Paiement effectué avec succès!\nVoulez-vous ouvrir la facture?",
                    "Facture Générée",
                    JOptionPane.YES_NO_OPTION);

            if (choix == JOptionPane.YES_OPTION) {
                FacturePDFGenerator.ouvrirFacture(cheminFacture);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Paiement effectué mais erreur lors de la génération de la facture",
                    "Avertissement",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // Vérifier si une ligne est sélectionnée
        int ligneSelectionnee = jTable1.getSelectedRow();

        if (ligneSelectionnee == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un paiement dans le tableau",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Récupérer l'ID du paiement - avec vérification de type
            Object idObj = jTable1.getValueAt(ligneSelectionnee, 0);
            if (idObj == null) {
                JOptionPane.showMessageDialog(this,
                        "Impossible de récupérer l'ID du paiement",
                        "Erreur de données",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int idPaiement;
            try {
                idPaiement = (int) idObj;
            } catch (ClassCastException e) {
                // Si ce n'est pas un int, essayer de le convertir
                idPaiement = Integer.parseInt(idObj.toString());
            }

            PaiementDAO paiementDAO = new PaiementDAO();
            Paiement paiement = paiementDAO.getById(idPaiement);

            if (paiement != null) {
                // Afficher un message d'attente
                JOptionPane.showMessageDialog(this,
                        "Génération de la facture en cours...",
                        "Veuillez patienter",
                        JOptionPane.INFORMATION_MESSAGE);

                // Générer la facture
                String cheminFacture = FacturePDFGenerator.genererFacture(paiement);

                if (cheminFacture != null) {
                    // La boîte de dialogue d'ouverture est déjà gérée dans ouvrirFacture()
                    FacturePDFGenerator.ouvrirFacture(cheminFacture);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "La génération de la facture a échoué ou a été annulée",
                            "Échec de génération",
                            JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Paiement non trouvé pour l'ID: " + idPaiement,
                        "Données introuvables",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Format d'ID invalide: " + e.getMessage(),
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la génération de la facture:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    // Timer pour éviter les recherches trop fréquentes
    private Timer rechercheTimer = new Timer(300, e -> lancerRecherchePaiements());

    {
        rechercheTimer.setRepeats(false);
    }

    private void executerRechercheAvecDelai() {
        rechercheTimer.restart();
    }

// Méthode principale de recherche
    private void lancerRecherchePaiements() {
        String texteRecherche = RecherchePaiemTextField.getText().trim();

        try {
            PaiementDAO paiementDAO = new PaiementDAO();
            List<Paiement> resultats;

            if (texteRecherche.isEmpty()) {
                resultats = paiementDAO.getAll();
            } else {
                resultats = paiementDAO.rechercher(texteRecherche);

                // Afficher message si aucun résultat
                if (resultats.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Aucun paiement trouvé pour : \"" + texteRecherche + "\"",
                            "Aucun résultat",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }

            afficherResultatsRecherchePaiements(resultats);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la recherche: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherResultatsRecherchePaiements(List<Paiement> paiements) {
        try {
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            model.setColumnIdentifiers(new String[]{"ID", "Réservation (Propriétaire - Véhicule)", "Montant", "Date", "Mode", "Statut"});

            ReservationDAO reservationDAO = new ReservationDAO();

            for (Paiement p : paiements) {
                String reservationDetails = reservationDAO.getReservationDetails(p.getReservationId());

                model.addRow(new Object[]{
                    p.getId(),
                    reservationDetails,
                    String.format("%.2f Ar", p.getMontant()),
                    p.getDatePaiement(),
                    p.getModePaiement(),
                    p.getStatut()
                });
            }

            jTable1.setModel(model);
            configurerTableRendu(jTable1);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'affichage des résultats: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AjouterButtonPai;
    private com.toedter.calendar.JDateChooser DatePaimentDateChooser;
    private javax.swing.JComboBox<String> ModePaiementComboBox;
    private javax.swing.JButton ModifierButtonPai;
    private javax.swing.JTextField MontantTextField;
    private javax.swing.JComboBox<String> PaiementReservationComboBox;
    private javax.swing.JTextField RecherchePaiemTextField;
    private javax.swing.JButton SupprimerButtonPai;
    private javax.swing.JButton jButton1;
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
    // End of variables declaration//GEN-END:variables
}
