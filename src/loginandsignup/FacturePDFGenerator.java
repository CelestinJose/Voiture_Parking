/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package loginandsignup;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import dao.EmplacementParking;
import dao.EmplacementParkingDAO;
import dao.Paiement;
import dao.PaiementDAO;
import dao.Proprietaire;
import dao.ProprietaireDAO;
import dao.Reservation;
import dao.ReservationDAO;
import dao.Vehicule;
import dao.VehiculeDAO;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 *
 * @author Celestin
 */
public class FacturePDFGenerator {

    public static String genererFacture(Paiement paiement) {
        FileOutputStream fos = null;
        Document document = null;
        String cheminComplet = null; // Déclarer la variable ici

        try {
            // Récupérer les données nécessaires
            PaiementDAO paiementDAO = new PaiementDAO();
            ReservationDAO reservationDAO = new ReservationDAO();
            VehiculeDAO vehiculeDAO = new VehiculeDAO();
            ProprietaireDAO proprietaireDAO = new ProprietaireDAO();
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO();

            Reservation reservation = reservationDAO.getById(paiement.getReservationId());
            Vehicule vehicule = vehiculeDAO.getById(reservation.getVehiculeId());
            Proprietaire proprietaire = proprietaireDAO.getProprietaire(vehicule.getProprietaireId());
            String emplacement = "N/A";
            try {
                // Récupérer l'emplacement par son ID
                EmplacementParking emp = emplacementDAO.getById(reservation.getEmplacementId());
                if (emp != null) {
                    emplacement = emp.getCodeEmplacement();
                }
            } catch (Exception e) {
                System.out.println("Erreur récupération emplacement: " + e.getMessage());
                emplacement = "ID: " + reservation.getEmplacementId();
            }

            // Créer le nom du fichier par défaut
            SimpleDateFormat sdfDate = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String timestamp = sdfDate.format(new Date());
            String nomFichier = "Facture_" + paiement.getId() + "_" + timestamp + ".pdf";
            
            // Demander à l'utilisateur où sauvegarder
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(nomFichier));
            fileChooser.setDialogTitle("Sauvegarder la facture");
            
            int result = fileChooser.showSaveDialog(null);
            if (result != JFileChooser.APPROVE_OPTION) {
                // L'utilisateur a annulé
                JOptionPane.showMessageDialog(null, 
                    "Génération de facture annulée", 
                    "Annulé", 
                    JOptionPane.INFORMATION_MESSAGE);
                return null;
            }
            
            File selectedFile = fileChooser.getSelectedFile();
            cheminComplet = selectedFile.getAbsolutePath();
            
            // S'assurer que le fichier a l'extension .pdf
            if (!cheminComplet.toLowerCase().endsWith(".pdf")) {
                cheminComplet += ".pdf";
            }

            // Créer le document PDF
            document = new Document(PageSize.A4);
            fos = new FileOutputStream(cheminComplet);
            PdfWriter writer = PdfWriter.getInstance(document, fos);

            document.open();

            // Logo (optionnel) - Version améliorée
            try {
                // Essayer plusieurs emplacements pour le logo
                File logoFile = new File("logo.png");
                if (!logoFile.exists()) {
                    logoFile = new File("/Icon/Home.jpg");
                }
                if (!logoFile.exists()) {
                    logoFile = new File("/Icon/Home.jpg");
                }
                
                if (logoFile.exists()) {
                    Image logo = Image.getInstance(logoFile.getAbsolutePath());
                    logo.scaleToFit(100, 100);
                    logo.setAlignment(Element.ALIGN_LEFT);
                    document.add(logo);
                } else {
                    // Ajouter un en-tête textuel si pas de logo
                    Paragraph header = new Paragraph("ePARKING", 
                        new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.BLUE));
                    header.setAlignment(Element.ALIGN_LEFT);
                    document.add(header);
                }
            } catch (Exception e) {
                // Pas de logo, on continue sans erreur
                Paragraph header = new Paragraph("ePARKING", 
                    new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.BLUE));
                header.setAlignment(Element.ALIGN_LEFT);
                document.add(header);
            }

            // Titre
            Font fontTitre = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, BaseColor.BLUE);
            Paragraph titre = new Paragraph("FACTURE DE PAIEMENT", fontTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(20);
            document.add(titre);

            // Informations de l'entreprise
            Font fontEntete = new Font(Font.FontFamily.HELVETICA, 10);
            Paragraph entete = new Paragraph();
            entete.add(new Chunk("eParking\n",
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
//            entete.add(new Chunk("123 Avenue de la Liberté\n", fontEntete));
            entete.add(new Chunk("Toliara 601, Madagascar\n", fontEntete));
//            entete.add(new Chunk("Tél: +261 34 00 000 00\n", fontEntete));
//            entete.add(new Chunk("Email: contact@parking-mg.mg\n", fontEntete));
            entete.setSpacingAfter(15);
            document.add(entete);

            // Ligne séparatrice
            document.add(Chunk.NEWLINE);
            PdfPTable separateur = new PdfPTable(1);
            separateur.setWidthPercentage(100);
            PdfPCell cellSeparateur = new PdfPCell();
            cellSeparateur.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cellSeparateur.setFixedHeight(2);
            separateur.addCell(cellSeparateur);
            document.add(separateur);

            // Informations du client
            Font fontSousTitre = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Paragraph clientTitre = new Paragraph("INFORMATIONS CLIENT", fontSousTitre);
            clientTitre.setSpacingAfter(10);
            document.add(clientTitre);

            PdfPTable tableClient = new PdfPTable(2);
            tableClient.setWidthPercentage(100);
            tableClient.setSpacingBefore(10);
            tableClient.setSpacingAfter(15);

            addCell(tableClient, "Nom complet:", 
                    (proprietaire.getNom() != null ? proprietaire.getNom() : "") + " " + 
                    (proprietaire.getPrenom() != null ? proprietaire.getPrenom() : ""));
            addCell(tableClient, "Téléphone:", 
                    proprietaire.getTelephone() != null ? proprietaire.getTelephone() : "N/A");

            document.add(tableClient);

            // Détails de la réservation
            Paragraph reservationTitre = new Paragraph("DÉTAILS DE LA RÉSERVATION", fontSousTitre);
            reservationTitre.setSpacingAfter(10);
            document.add(reservationTitre);

            PdfPTable tableReservation = new PdfPTable(2);
            tableReservation.setWidthPercentage(100);
            tableReservation.setSpacingBefore(10);
            tableReservation.setSpacingAfter(15);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            addCell(tableReservation, "Numéro facture:", "FACT-" + paiement.getId());
            addCell(tableReservation, "Date facture:", sdf.format(new Date()));
            addCell(tableReservation, "Numéro réservation:", String.valueOf(reservation.getId()));
            addCell(tableReservation, "Date d'entrée:", 
                    reservation.getDateEntree() != null ? sdf.format(reservation.getDateEntree()) : "N/A");
            addCell(tableReservation, "Date de sortie:", 
                    reservation.getDateSortie() != null ? sdf.format(reservation.getDateSortie()) : "N/A");
            addCell(tableReservation, "Emplacement:", emplacement);
            
            // Information véhicule
            String vehiculeInfo = "";
            if (vehicule.getMarque() != null && !vehicule.getMarque().isEmpty()) {
                vehiculeInfo = vehicule.getMarque();
                if (vehicule.getType() != null && !vehicule.getType().isEmpty()) {
                    vehiculeInfo += " (" + vehicule.getType() + ")";
                }
            } else {
                vehiculeInfo = "Véhicule ID: " + vehicule.getId();
            }
            addCell(tableReservation, "Véhicule:", vehiculeInfo);
            
            addCell(tableReservation, "Plaque:", 
                    vehicule.getPlaque() != null ? vehicule.getPlaque() : "N/A");

            document.add(tableReservation);

            // Détails du paiement
            Paragraph paiementTitre = new Paragraph("DÉTAILS DU PAIEMENT", fontSousTitre);
            paiementTitre.setSpacingAfter(10);
            document.add(paiementTitre);

            PdfPTable tablePaiement = new PdfPTable(2);
            tablePaiement.setWidthPercentage(100);
            tablePaiement.setSpacingBefore(10);
            tablePaiement.setSpacingAfter(15);

            addCell(tablePaiement, "Montant:", String.format("%.2f Ar", paiement.getMontant()));
            addCell(tablePaiement, "Mode de paiement:", 
                    paiement.getModePaiement() != null ? paiement.getModePaiement() : "N/A");
            addCell(tablePaiement, "Date paiement:", 
                    paiement.getDatePaiement() != null ? sdf.format(paiement.getDatePaiement()) : "N/A");
            addCell(tablePaiement, "Statut:", 
                    paiement.getStatut() != null ? paiement.getStatut() : "N/A");

            document.add(tablePaiement);

            // Total
            PdfPTable tableTotal = new PdfPTable(2);
            tableTotal.setWidthPercentage(50);
            tableTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tableTotal.setSpacingBefore(20);

            Font fontTotal = new Font(Font.FontFamily.HELVETICA, 15, Font.BOLD, BaseColor.RED);
            PdfPCell cellLibelle = new PdfPCell(new Phrase("TOTAL À PAYER:", fontTotal));
            cellLibelle.setBorder(Rectangle.NO_BORDER);
            cellLibelle.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tableTotal.addCell(cellLibelle);

            PdfPCell cellMontant = new PdfPCell(new Phrase(
                    String.format("%.2f Ar", paiement.getMontant()), fontTotal));
            cellMontant.setBorder(Rectangle.NO_BORDER);
            cellMontant.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tableTotal.addCell(cellMontant);

            document.add(tableTotal);

            // Notes de bas de page
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            Paragraph notes = new Paragraph(
                    "Merci pour votre confiance!\n"
                    + "Cette facture est générée automatiquement et fait foi de paiement.\n"
                    + "Pour toute réclamation, merci de contacter notre service client.",
                    new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.DARK_GRAY)
            );
            notes.setAlignment(Element.ALIGN_CENTER);
            document.add(notes);

            document.close();
            fos.close();
            
            // Afficher le chemin où la facture a été sauvegardée
            System.out.println("Facture sauvegardée : " + cheminComplet);
            
            return cheminComplet;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Erreur lors de la génération de la facture: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (document != null && document.isOpen()) {
                    document.close();
                }
                if (fos != null) {
                    fos.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void addCell(PdfPTable table, String libelle, String valeur) {
        Font fontLibelle = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font fontValeur = new Font(Font.FontFamily.HELVETICA, 10);

        PdfPCell cellLibelle = new PdfPCell(new Phrase(libelle, fontLibelle));
        cellLibelle.setBorder(Rectangle.BOTTOM);
        cellLibelle.setPaddingBottom(5);
        table.addCell(cellLibelle);

        PdfPCell cellValeur = new PdfPCell(new Phrase(valeur != null ? valeur : "", fontValeur));
        cellValeur.setBorder(Rectangle.BOTTOM);
        cellValeur.setPaddingBottom(5);
        table.addCell(cellValeur);
    }

    public static void ouvrirFacture(String cheminFichier) {
        if (cheminFichier == null) {
            JOptionPane.showMessageDialog(null,
                    "Aucun fichier à ouvrir.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        try {
            File file = new File(cheminFichier);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(null,
                        "Le fichier n'existe pas:\n" + cheminFichier,
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Demander confirmation avant d'ouvrir
            int choix = JOptionPane.showConfirmDialog(null,
                    "Facture générée avec succès!\n\n" +
                    "Emplacement : " + cheminFichier + "\n\n" +
                    "Voulez-vous ouvrir la facture maintenant?",
                    "Facture Générée",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (choix == JOptionPane.YES_OPTION) {
                String os = System.getProperty("os.name").toLowerCase();

                if (os.contains("win")) {
                    // Windows
                    Runtime.getRuntime().exec(new String[]{"cmd.exe", "/c", "start", "\"\"", cheminFichier});
                } else if (os.contains("mac")) {
                    // Mac
                    Runtime.getRuntime().exec(new String[]{"open", cheminFichier});
                } else {
                    // Linux/Unix
                    Runtime.getRuntime().exec(new String[]{"xdg-open", cheminFichier});
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Facture générée : " + cheminFichier
                    + "\n\nOuvrez manuellement le fichier.\n"
                    + "Erreur : " + e.getMessage(),
                    "Facture Générée",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}