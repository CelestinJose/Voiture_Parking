/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package loginandsignup;

import dao.DatabaseConnection;
import dao.EmplacementParkingDAO;
import dao.PaiementDAO;
import dao.ReservationDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 *
 * @author José Célestin
 */
//ACCEUIL avec de graphe
public class Contenu1 extends javax.swing.JPanel {

    /**
     * Creates new form contenu1
     */
    public Contenu1() {
        initComponents();
        initDashboard();

        jourBtn.setText("Jours");
        anneeBtn.setText("Annee");
        moisBtn.setText("Mois");

        // Ajoutez les écouteurs d'événements ici
        jourBtn.addActionListener(e -> {
            try {
                Connection conn = DatabaseConnection.getConnection();
                createRevenueBarChart(new PaiementDAO(conn), "jour");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        moisBtn.addActionListener(e -> {
            try {
                Connection conn = DatabaseConnection.getConnection();
                createRevenueBarChart(new PaiementDAO(conn), "mois");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        anneeBtn.addActionListener(e -> {
            try {
                Connection conn = DatabaseConnection.getConnection();
                createRevenueBarChart(new PaiementDAO(conn), "année");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void initDashboard() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO(conn);
            ReservationDAO reservationDAO = new ReservationDAO(conn);
            PaiementDAO paiementDAO = new PaiementDAO(conn);

            // Mettre à jour les labels
            PlacesdisponiblesLabelValeur.setText(
                    emplacementDAO.getNombrePlacesDisponibles() + "/"
                    + emplacementDAO.getNombreTotalPlaces());

            RéservationsactivesLabelValeur.setText(
                    String.valueOf(reservationDAO.getNombreReservationsActives()));

            RevenusaujourdhuiLabelValeur.setText(
                    String.format("%.2f Ar", paiementDAO.getRevenusAujourdhui()));

            // Modes de paiement - avec gestion robuste
        try {
            Map<String, Integer> statsPaiement = paiementDAO.getStatsModesPaiementText();
            
            // Initialiser les compteurs
            int especeTotal = 0;
            int mobileMoneyTotal = 0;
            
            if (statsPaiement != null) {
                for (Map.Entry<String, Integer> entry : statsPaiement.entrySet()) {
                    String mode = entry.getKey().toLowerCase();
                    int count = entry.getValue();
                    
                    if (mode.contains("espèce") || mode.contains("espece") || mode.equals("cash")) {
                        especeTotal += count;
                    } else if (mode.contains("mobile") || mode.contains("mvola") || mode.contains("orange money")) {
                        mobileMoneyTotal += count;
                    }
                }
            }
            
            // Mettre à jour les labels
            EspeceLabelValeur.setText("Espèce: " + especeTotal);
            MobileMoneyLabelValeur.setText("Mobile Money: " + mobileMoneyTotal);
            
        } catch (Exception e) {
            System.err.println("Erreur stats paiement: " + e.getMessage());
            // Valeurs par défaut
            EspeceLabelValeur.setText("Espèce: 0");
            MobileMoneyLabelValeur.setText("Mobile Money: 0");
        }

            // Créer et afficher les graphiques
            createChart(emplacementDAO, reservationDAO, paiementDAO);

        } catch (SQLException e) {
            e.printStackTrace();
            // Gérer l'erreur
        }
    }

    private void createChart(EmplacementParkingDAO emplacementDAO, ReservationDAO reservationDAO,
            PaiementDAO paiementDAO) throws SQLException {
        // Premier graphique - Statut du parking
        createParkingStatusChart(emplacementDAO, reservationDAO);

        // Deuxième graphique - Modes de paiement
        createPaymentMethodsChart(paiementDAO);

        // Troisième graphique - Revenus par date (par défaut pour le mois)
        createRevenueBarChart(paiementDAO, "mois");
    }

    private void createParkingStatusChart(EmplacementParkingDAO emplacementDAO, ReservationDAO reservationDAO) throws SQLException {
        // Créer le dataset pour le premier graphique
        DefaultPieDataset dataset = new DefaultPieDataset();

        int placesDisponibles = emplacementDAO.getNombrePlacesDisponibles();
        int placesOccupees = emplacementDAO.getNombreTotalPlaces() - placesDisponibles;
        int reservationsActives = reservationDAO.getNombreReservationsActives();

        dataset.setValue("Places disponibles", placesDisponibles);
        dataset.setValue("Places occupées", placesOccupees);
        dataset.setValue("Réservations actives", reservationsActives);

        // Créer le graphique
        JFreeChart chart = ChartFactory.createPieChart(
                "Statut du parking", // titre
                dataset, // données
                true, // légende
                true, // tooltips
                false);             // URLs

        // Personnaliser l'apparence
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setSectionPaint("Places disponibles", Color.GREEN);
        plot.setSectionPaint("Places occupées", Color.RED);
        plot.setSectionPaint("Réservations actives", Color.BLUE);
        customizeChart(chart);

        // Création du ChartPanel avec une taille réduite
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                // Définir la taille préférée du graphique (largeur, hauteur)
                return new Dimension(300, 250); // Taille réduite par rapport à la taille par défaut
            }
        };

        // Configuration supplémentaire du ChartPanel
        chartPanel.setDomainZoomable(false); // Désactive le zoom
        chartPanel.setRangeZoomable(false);  // Désactive le zoom
        chartPanel.setDisplayToolTips(true); // Active les infobulles

        // Ajouter le graphique à Chart1Panel
        Chart1Panel.removeAll();
        Chart1Panel.setLayout(new BorderLayout());
        Chart1Panel.add(chartPanel, BorderLayout.CENTER); // Utiliser notre chartPanel personnalisé
        Chart1Panel.revalidate();
        Chart1Panel.repaint();
    }

   private void createPaymentMethodsChart(PaiementDAO paiementDAO) {
    try {
        // Créer le dataset pour le deuxième graphique
        DefaultPieDataset dataset = new DefaultPieDataset();

        Map<String, Integer> statsPaiement = paiementDAO.getStatsModesPaiementText();
        
        // Vérifier si des données existent
        if (statsPaiement != null && !statsPaiement.isEmpty()) {
            for (Map.Entry<String, Integer> entry : statsPaiement.entrySet()) {
                String key = entry.getKey();
                Integer value = entry.getValue();
                
                // Vérifier que les valeurs ne sont pas null
                if (key != null && value != null && value > 0) {
                    dataset.setValue(key, value);
                }
            }
        }
        
        // Si le dataset est vide (aucune donnée ou toutes les valeurs sont 0)
        if (dataset.getItemCount() == 0) {
            dataset.setValue("Aucun paiement", 1);
        }

        // Créer le graphique
        JFreeChart chart = ChartFactory.createPieChart(
                "Modes de paiement", // titre
                dataset, // données
                true, // légende
                true, // tooltips
                false);              // URLs

        // Personnaliser l'apparence
        PiePlot plot = (PiePlot) chart.getPlot();
        
        // Définir les couleurs dynamiquement
        for (int i = 0; i < dataset.getItemCount(); i++) {
            Comparable key = dataset.getKey(i);
            String keyString = key.toString().toLowerCase();
            
            if (keyString.contains("espèce") || keyString.contains("espece") || keyString.equals("cash")) {
                plot.setSectionPaint(key, Color.ORANGE);
            } else if (keyString.contains("mobile") || keyString.contains("mvola") || keyString.contains("orange")) {
                plot.setSectionPaint(key, Color.CYAN);
            } else if (keyString.contains("carte")) {
                plot.setSectionPaint(key, Color.GREEN);
            } else if (keyString.contains("aucun")) {
                plot.setSectionPaint(key, Color.LIGHT_GRAY);
            } else {
                // Couleur par défaut pour les autres modes
                plot.setSectionPaint(key, Color.MAGENTA);
            }
        }
        
        customizeChart(chart);

        // Création du ChartPanel avec une taille réduite
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                // Définir la taille préférée du graphique (largeur, hauteur)
                return new Dimension(300, 250); // Même taille que le premier graphique
            }
        };

        // Configuration supplémentaire du ChartPanel
        chartPanel.setDomainZoomable(false);
        chartPanel.setRangeZoomable(false);
        chartPanel.setDisplayToolTips(true);

        // Ajouter le graphique à Chart2Panel
        Chart2Panel.removeAll();
        Chart2Panel.setLayout(new BorderLayout());
        Chart2Panel.add(chartPanel, BorderLayout.CENTER);
        Chart2Panel.revalidate();
        Chart2Panel.repaint();
        
    } catch (Exception e) {
        e.printStackTrace();
        
        // En cas d'erreur, afficher un message dans le panel
        Chart2Panel.removeAll();
        Chart2Panel.setLayout(new BorderLayout());
        JLabel errorLabel = new JLabel("Erreur chargement des modes de paiement");
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        Chart2Panel.add(errorLabel, BorderLayout.CENTER);
        Chart2Panel.revalidate();
        Chart2Panel.repaint();
    }
}

    private void createRevenueBarChart(PaiementDAO paiementDAO, String periode) throws SQLException {
        // Récupérer les données
        Map<String, Double> revenus = paiementDAO.getRevenusParPeriode(periode);

        // Créer le dataset
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : revenus.entrySet()) {
            dataset.addValue(entry.getValue(), "Revenus", entry.getKey());
        }

        // Créer le graphique
        JFreeChart chart = ChartFactory.createBarChart(
                "Revenus par " + periode, // titre
                "Date", // axe X
                "Montant (Ar)", // axe Y
                dataset, // données
                PlotOrientation.VERTICAL, // orientation
                true, // légende
                true, // tooltips
                false // URLs
        );

        // Personnaliser l'apparence
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(79, 129, 189)); // Couleur bleue pour les barres
        renderer.setShadowVisible(false);

        // Ajouter le graphique au panel
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(400, 300);
            }
        };

        ChartBarreRevenuspardatePanel.removeAll();
        ChartBarreRevenuspardatePanel.setLayout(new BorderLayout());
        ChartBarreRevenuspardatePanel.add(chartPanel, BorderLayout.CENTER);
        ChartBarreRevenuspardatePanel.revalidate();
        ChartBarreRevenuspardatePanel.repaint();
    }

    private void customizeChart(JFreeChart chart) {
        // Personnalisation commune aux deux graphiques
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(null);
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        plot.setLabelBackgroundPaint(new Color(240, 240, 240));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanelPlaceDispo = new javax.swing.JPanel();
        PlacesdisponiblesLabel = new javax.swing.JLabel();
        PlacesdisponiblesLabelValeur = new javax.swing.JLabel();
        jPanelReservationencour = new javax.swing.JPanel();
        RéservationsactivesLabel = new javax.swing.JLabel();
        RéservationsactivesLabelValeur = new javax.swing.JLabel();
        jPanelRevenuaujou = new javax.swing.JPanel();
        RevenusaujourdhuiLabel = new javax.swing.JLabel();
        RevenusaujourdhuiLabelValeur = new javax.swing.JLabel();
        jPanelModePaiement = new javax.swing.JPanel();
        ModesdepaiementLabel = new javax.swing.JLabel();
        EspeceLabelValeur = new javax.swing.JLabel();
        MobileMoneyLabelValeur = new javax.swing.JLabel();
        Chart1Panel = new javax.swing.JPanel();
        Chart2Panel = new javax.swing.JPanel();
        ChartBarreRevenuspardatePanel = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jourBtn = new javax.swing.JButton();
        anneeBtn = new javax.swing.JButton();
        moisBtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(204, 0, 153));

        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanelPlaceDispo.setBackground(new java.awt.Color(153, 255, 255));
        jPanelPlaceDispo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        PlacesdisponiblesLabel.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        PlacesdisponiblesLabel.setText("Places disponibles");

        PlacesdisponiblesLabelValeur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        PlacesdisponiblesLabelValeur.setText("n/n");

        javax.swing.GroupLayout jPanelPlaceDispoLayout = new javax.swing.GroupLayout(jPanelPlaceDispo);
        jPanelPlaceDispo.setLayout(jPanelPlaceDispoLayout);
        jPanelPlaceDispoLayout.setHorizontalGroup(
            jPanelPlaceDispoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelPlaceDispoLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanelPlaceDispoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(PlacesdisponiblesLabelValeur, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(PlacesdisponiblesLabel))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanelPlaceDispoLayout.setVerticalGroup(
            jPanelPlaceDispoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelPlaceDispoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(PlacesdisponiblesLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                .addComponent(PlacesdisponiblesLabelValeur)
                .addGap(31, 31, 31))
        );

        jPanelReservationencour.setBackground(new java.awt.Color(153, 255, 255));
        jPanelReservationencour.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        RéservationsactivesLabel.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        RéservationsactivesLabel.setText("Réservations actives");

        RéservationsactivesLabelValeur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        RéservationsactivesLabelValeur.setText("n");

        javax.swing.GroupLayout jPanelReservationencourLayout = new javax.swing.GroupLayout(jPanelReservationencour);
        jPanelReservationencour.setLayout(jPanelReservationencourLayout);
        jPanelReservationencourLayout.setHorizontalGroup(
            jPanelReservationencourLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelReservationencourLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanelReservationencourLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(RéservationsactivesLabel)
                    .addGroup(jPanelReservationencourLayout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(RéservationsactivesLabelValeur, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        jPanelReservationencourLayout.setVerticalGroup(
            jPanelReservationencourLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelReservationencourLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(RéservationsactivesLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(RéservationsactivesLabelValeur)
                .addGap(31, 31, 31))
        );

        jPanelRevenuaujou.setBackground(new java.awt.Color(153, 255, 255));
        jPanelRevenuaujou.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        RevenusaujourdhuiLabel.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        RevenusaujourdhuiLabel.setText("Revenus aujourd'hui");

        RevenusaujourdhuiLabelValeur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        RevenusaujourdhuiLabelValeur.setText("nnn ar");

        javax.swing.GroupLayout jPanelRevenuaujouLayout = new javax.swing.GroupLayout(jPanelRevenuaujou);
        jPanelRevenuaujou.setLayout(jPanelRevenuaujouLayout);
        jPanelRevenuaujouLayout.setHorizontalGroup(
            jPanelRevenuaujouLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelRevenuaujouLayout.createSequentialGroup()
                .addGroup(jPanelRevenuaujouLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanelRevenuaujouLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(RevenusaujourdhuiLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanelRevenuaujouLayout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(RevenusaujourdhuiLabelValeur, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanelRevenuaujouLayout.setVerticalGroup(
            jPanelRevenuaujouLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelRevenuaujouLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(RevenusaujourdhuiLabel)
                .addGap(38, 38, 38)
                .addComponent(RevenusaujourdhuiLabelValeur)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanelModePaiement.setBackground(new java.awt.Color(153, 255, 255));
        jPanelModePaiement.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        ModesdepaiementLabel.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        ModesdepaiementLabel.setText("Modes de paiement");

        EspeceLabelValeur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        EspeceLabelValeur.setText("n");

        MobileMoneyLabelValeur.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        MobileMoneyLabelValeur.setText("n");

        javax.swing.GroupLayout jPanelModePaiementLayout = new javax.swing.GroupLayout(jPanelModePaiement);
        jPanelModePaiement.setLayout(jPanelModePaiementLayout);
        jPanelModePaiementLayout.setHorizontalGroup(
            jPanelModePaiementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelModePaiementLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanelModePaiementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(MobileMoneyLabelValeur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(EspeceLabelValeur, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelModePaiementLayout.createSequentialGroup()
                .addContainerGap(38, Short.MAX_VALUE)
                .addComponent(ModesdepaiementLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );
        jPanelModePaiementLayout.setVerticalGroup(
            jPanelModePaiementLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelModePaiementLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ModesdepaiementLabel)
                .addGap(18, 18, 18)
                .addComponent(EspeceLabelValeur)
                .addGap(18, 18, 18)
                .addComponent(MobileMoneyLabelValeur)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        Chart1Panel.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout Chart1PanelLayout = new javax.swing.GroupLayout(Chart1Panel);
        Chart1Panel.setLayout(Chart1PanelLayout);
        Chart1PanelLayout.setHorizontalGroup(
            Chart1PanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 165, Short.MAX_VALUE)
        );
        Chart1PanelLayout.setVerticalGroup(
            Chart1PanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        Chart2Panel.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout Chart2PanelLayout = new javax.swing.GroupLayout(Chart2Panel);
        Chart2Panel.setLayout(Chart2PanelLayout);
        Chart2PanelLayout.setHorizontalGroup(
            Chart2PanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 177, Short.MAX_VALUE)
        );
        Chart2PanelLayout.setVerticalGroup(
            Chart2PanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 149, Short.MAX_VALUE)
        );

        ChartBarreRevenuspardatePanel.setBackground(new java.awt.Color(204, 255, 255));

        javax.swing.GroupLayout ChartBarreRevenuspardatePanelLayout = new javax.swing.GroupLayout(ChartBarreRevenuspardatePanel);
        ChartBarreRevenuspardatePanel.setLayout(ChartBarreRevenuspardatePanelLayout);
        ChartBarreRevenuspardatePanelLayout.setHorizontalGroup(
            ChartBarreRevenuspardatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        ChartBarreRevenuspardatePanelLayout.setVerticalGroup(
            ChartBarreRevenuspardatePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 278, Short.MAX_VALUE)
        );

        jPanel4.setBackground(new java.awt.Color(204, 204, 204));

        jourBtn.setBackground(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow"));
        jourBtn.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jourBtn.setText("Jours");
        jourBtn.setBorder(javax.swing.BorderFactory.createLineBorder(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow")));

        anneeBtn.setBackground(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow"));
        anneeBtn.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        anneeBtn.setText("Annee");
        anneeBtn.setBorder(javax.swing.BorderFactory.createLineBorder(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow")));

        moisBtn.setBackground(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow"));
        moisBtn.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        moisBtn.setText("Mois");
        moisBtn.setBorder(javax.swing.BorderFactory.createLineBorder(javax.swing.UIManager.getDefaults().getColor("Button.darkShadow")));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jourBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(moisBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(56, 56, 56)
                .addComponent(anneeBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jourBtn)
                    .addComponent(moisBtn)
                    .addComponent(anneeBtn))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        jLabel1.setText("ACCEUIL");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jPanelPlaceDispo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanelReservationencour, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(Chart1Panel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(40, 40, 40)
                                .addComponent(Chart2Panel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(0, 20, Short.MAX_VALUE)
                                .addComponent(jPanelRevenuaujou, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanelModePaiement, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(ChartBarreRevenuspardatePanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(24, 24, 24))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanelRevenuaujou, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanelModePaiement, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanelReservationencour, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanelPlaceDispo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(Chart1Panel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Chart2Panel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(185, 185, 185))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(ChartBarreRevenuspardatePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())))
        );

        jPanel1.add(jPanel2, java.awt.BorderLayout.CENTER);

        jScrollPane2.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 702, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 498, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Chart1Panel;
    private javax.swing.JPanel Chart2Panel;
    private javax.swing.JPanel ChartBarreRevenuspardatePanel;
    private javax.swing.JLabel EspeceLabelValeur;
    private javax.swing.JLabel MobileMoneyLabelValeur;
    private javax.swing.JLabel ModesdepaiementLabel;
    private javax.swing.JLabel PlacesdisponiblesLabel;
    private javax.swing.JLabel PlacesdisponiblesLabelValeur;
    private javax.swing.JLabel RevenusaujourdhuiLabel;
    private javax.swing.JLabel RevenusaujourdhuiLabelValeur;
    private javax.swing.JLabel RéservationsactivesLabel;
    private javax.swing.JLabel RéservationsactivesLabelValeur;
    private javax.swing.JButton anneeBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanelModePaiement;
    private javax.swing.JPanel jPanelPlaceDispo;
    private javax.swing.JPanel jPanelReservationencour;
    private javax.swing.JPanel jPanelRevenuaujou;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton jourBtn;
    private javax.swing.JButton moisBtn;
    // End of variables declaration//GEN-END:variables
}
