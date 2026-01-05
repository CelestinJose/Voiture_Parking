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
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BarcodeQRCode;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import dao.EmplacementParking;
import dao.EmplacementParkingDAO;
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
import javax.swing.JOptionPane;

/**
 *
 * @author Celestin
 */
public class TicketPDFGenerator {

    // Taille personnalisée pour un ticket (largeur x hauteur en points)
    // Format ticket standard : 80mm x 200mm (environ 227 x 567 points)
    private static final Rectangle TICKET_SIZE = new Rectangle(227, 567);

    public static String genererTicketAvecChemin(Reservation reservation, String cheminComplet) {
        FileOutputStream fos = null;
        Document document = null;

        try {
            // Récupérer les données nécessaires
            ReservationDAO reservationDAO = new ReservationDAO();
            VehiculeDAO vehiculeDAO = new VehiculeDAO();
            ProprietaireDAO proprietaireDAO = new ProprietaireDAO();
            EmplacementParkingDAO emplacementDAO = new EmplacementParkingDAO();

            // Récupérer les détails
            Vehicule vehicule = vehiculeDAO.getById(reservation.getVehiculeId());
            Proprietaire proprietaire = proprietaireDAO.getProprietaire(vehicule.getProprietaireId());
            EmplacementParking emplacement = emplacementDAO.getById(reservation.getEmplacementId());

            // Créer le dossier parent s'il n'existe pas
            File fichier = new File(cheminComplet);
            File dossierParent = fichier.getParentFile();
            if (!dossierParent.exists()) {
                dossierParent.mkdirs();
            }

            // Créer le document PDF en taille ticket
            document = new Document(TICKET_SIZE, 10, 10, 10, 10);
            fos = new FileOutputStream(cheminComplet);
            PdfWriter writer = PdfWriter.getInstance(document, fos);

            document.open();

            // En-tête du ticket
            Font fontTitre = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.BLACK);
            Paragraph titre = new Paragraph("TICKET DE STATIONNEMENT", fontTitre);
            titre.setAlignment(Element.ALIGN_CENTER);
            titre.setSpacingAfter(10);
            document.add(titre);

            // Ligne séparatrice
            document.add(Chunk.NEWLINE);
            PdfPTable separateur = new PdfPTable(1);
            separateur.setWidthPercentage(100);
            PdfPCell cellSeparateur = new PdfPCell();
            cellSeparateur.setBackgroundColor(BaseColor.BLACK);
            cellSeparateur.setFixedHeight(2);
            separateur.addCell(cellSeparateur);
            document.add(separateur);

            // Informations du parking
            Font fontInfo = new Font(Font.FontFamily.HELVETICA, 10);
            Paragraph infoParking = new Paragraph();
            infoParking.add(new Chunk("PARKING MANAGER\n",
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
//            infoParking.add(new Chunk("123 Avenue de la Liberté\n", fontInfo));
            infoParking.add(new Chunk("Toliara 601\n", fontInfo));
//            infoParking.add(new Chunk("Tél: 034 00 000 00\n", fontInfo));
            infoParking.setAlignment(Element.ALIGN_CENTER);
            infoParking.setSpacingAfter(10);
            document.add(infoParking);

            // Ligne séparatrice pointillée
            document.add(new Paragraph("---------------------------------------------------"));

            // Numéro de ticket
            Font fontNumTicket = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, BaseColor.RED);
            Paragraph numTicket = new Paragraph("TICKET #" + reservation.getId(), fontNumTicket);
            numTicket.setAlignment(Element.ALIGN_CENTER);
            numTicket.setSpacingAfter(15);
            document.add(numTicket);

            // Date et heure d'entrée
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            Font fontDate = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
            Paragraph dateEntree = new Paragraph("ENTRÉE: " + sdf.format(reservation.getDateEntree()), fontDate);
            dateEntree.setAlignment(Element.ALIGN_CENTER);
            dateEntree.setSpacingAfter(10);
            document.add(dateEntree);

            // CODE QR
            try {
                PdfContentByte cb = writer.getDirectContent();

                // Créer les données pour le QR code
                String qrData = createQRData(reservation, vehicule, proprietaire, emplacement);

                // Créer le QR code
                BarcodeQRCode qrcode = new BarcodeQRCode(qrData, 200, 200, null);
                Image qrcodeImage = qrcode.getImage();

                // Centrer et ajuster la taille du QR code
                qrcodeImage.setAlignment(Element.ALIGN_CENTER);
                qrcodeImage.scaleToFit(120, 120);

                // Ajouter une légende
                Paragraph qrLabel = new Paragraph("SCANNEZ POUR VÉRIFICATION",
                        new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.BLUE));
                qrLabel.setAlignment(Element.ALIGN_CENTER);
                qrLabel.setSpacingBefore(5);
                document.add(qrLabel);

                document.add(qrcodeImage);

                // Information encodée dans le QR
                Paragraph qrInfo = new Paragraph("ID: " + reservation.getId()
                        + " | " + sdf.format(reservation.getDateEntree()),
                        new Font(Font.FontFamily.HELVETICA, 6, Font.ITALIC));
                qrInfo.setAlignment(Element.ALIGN_CENTER);
                qrInfo.setSpacingAfter(10);
                document.add(qrInfo);

                document.add(Chunk.NEWLINE);
            } catch (Exception e) {
                System.out.println("QR code non généré: " + e.getMessage());
            }

            // Informations détaillées
            Font fontLabel = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD);
            Font fontValue = new Font(Font.FontFamily.HELVETICA, 9);

            PdfPTable tableInfo = new PdfPTable(2);
            tableInfo.setWidthPercentage(100);
            tableInfo.setSpacingBefore(10);
            tableInfo.setSpacingAfter(10);

//            // Propriétaire
//            addTicketCell(tableInfo, "Propriétaire:",
//                    proprietaire.getNom() + " " + proprietaire.getPrenom(), fontLabel, fontValue);

//            // Véhicule
//            addTicketCell(tableInfo, "Véhicule:",
//                    vehicule.getMarque() + " " + vehicule.getType(), fontLabel, fontValue);

//            // Plaque
//            addTicketCell(tableInfo, "Plaque:",
//                    vehicule.getPlaque(), fontLabel, fontValue);

//            // Emplacement
//            addTicketCell(tableInfo, "Emplacement:",
//                    emplacement.getCodeEmplacement() + " (" + emplacement.getTypeEmplacement() + ")", fontLabel, fontValue);

            document.add(tableInfo);

            // Ligne séparatrice pointillée
            document.add(new Paragraph("---------------------------------------------------"));

            // Instructions
            Font fontInstruction = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, BaseColor.RED);
            Paragraph instructions = new Paragraph();
            instructions.add(new Chunk("IMPORTANT:\n", fontInstruction));
            instructions.add(new Chunk("1. Conservez ce ticket\n", new Font(Font.FontFamily.HELVETICA, 7)));
            instructions.add(new Chunk("2. Présentez le QR code à la sortie\n", new Font(Font.FontFamily.HELVETICA, 7)));
            instructions.add(new Chunk("3. Scan possible avec smartphone\n", new Font(Font.FontFamily.HELVETICA, 7)));
            instructions.setAlignment(Element.ALIGN_CENTER);
            instructions.setSpacingAfter(5);
            document.add(instructions);

            // Pied de page
            Font fontPied = new Font(Font.FontFamily.HELVETICA, 6, Font.NORMAL, BaseColor.BLACK);
            Paragraph pied = new Paragraph(
                    "--- Ticket électronique sécurisé ---\n",fontPied);
            pied.setAlignment(Element.ALIGN_CENTER);
            document.add(pied);

            document.close();
            fos.close();

            System.out.println("Ticket généré avec succès: " + cheminComplet);
            return cheminComplet;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Erreur lors de la génération du ticket: " + e.getMessage(),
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

// Méthode pour créer les données QR
    private static String createQRData(Reservation reservation, Vehicule vehicule,
            Proprietaire proprietaire, EmplacementParking emplacement) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        StringBuilder qrData = new StringBuilder();
        qrData.append("{\n");
        qrData.append("  \"parking\": \"Parking Manager\",\n");
        qrData.append("  \"ticket_id\": \"").append(reservation.getId()).append("\",\n");
        qrData.append("  \"entry_date\": \"").append(sdf.format(reservation.getDateEntree())).append("\",\n");
        qrData.append("  \"vehicle\": {\n");
        qrData.append("    \"plate\": \"").append(vehicule.getPlaque()).append("\",\n");
        qrData.append("    \"brand\": \"").append(vehicule.getMarque()).append("\",\n");
        qrData.append("    \"type\": \"").append(vehicule.getType()).append("\"\n");
        qrData.append("  },\n");
        qrData.append("  \"owner\": {\n");
        qrData.append("    \"name\": \"").append(proprietaire.getNom()).append(" ").append(proprietaire.getPrenom()).append("\",\n");
        qrData.append("    \"phone\": \"").append(proprietaire.getTelephone()).append("\"\n");
        qrData.append("  },\n");
        qrData.append("  \"spot\": {\n");
        qrData.append("    \"code\": \"").append(emplacement.getCodeEmplacement()).append("\",\n");
        qrData.append("    \"type\": \"").append(emplacement.getTypeEmplacement()).append("\"\n");
        qrData.append("  },\n");
        qrData.append("  \"status\": \"").append(reservation.getStatut()).append("\",\n");
        qrData.append("  \"verification_url\": \"https://parking-mg.mg/verify/").append(reservation.getId()).append("\"\n");
        qrData.append("}");

        return qrData.toString();
    }

// Méthode pour ajouter une cellule au tableau
    private static void addTicketCell(PdfPTable table, String label, String value, Font fontLabel, Font fontValue) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, fontLabel));
        cellLabel.setBorder(Rectangle.NO_BORDER);
        cellLabel.setPaddingBottom(2);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Phrase(value != null ? value : "N/A", fontValue));
        cellValue.setBorder(Rectangle.NO_BORDER);
        cellValue.setPaddingBottom(2);
        table.addCell(cellValue);
    }

// Méthode pour ouvrir le ticket
    public static void ouvrirTicket(String cheminFichier) {
        try {
            File file = new File(cheminFichier);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(null,
                        "Le fichier ticket n'existe pas: " + cheminFichier,
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String os = System.getProperty("os.name").toLowerCase();

            // Ouvrir le ticket pour visualisation
            if (os.contains("win")) {
                Runtime.getRuntime().exec(new String[]{"cmd.exe", "/c", "start", "\"\"", cheminFichier});
            } else if (os.contains("mac")) {
                Runtime.getRuntime().exec(new String[]{"open", cheminFichier});
            } else {
                Runtime.getRuntime().exec(new String[]{"xdg-open", cheminFichier});
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Ticket généré: " + cheminFichier
                    + "\nOuvrez manuellement le fichier.\n"
                    + "Erreur: " + e.getMessage(),
                    "Ticket Généré",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Alternative: Format URL simple pour le QR code
    private static String createSimpleQRData(Reservation reservation) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return "PARKING:TICKET:"
                + reservation.getId() + ":"
                + sdf.format(reservation.getDateEntree()) + ":"
                + "STATUS:ACTIVE";
    }

    // Alternative: Format texte lisible
    private static String createTextQRData(Reservation reservation, Vehicule vehicule,
            Proprietaire proprietaire, EmplacementParking emplacement) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        return "TICKET DE PARKING\n"
                + "==================\n"
                + "ID: " + reservation.getId() + "\n"
                + "Date: " + sdf.format(reservation.getDateEntree()) + "\n"
                + "Véhicule: " + vehicule.getPlaque() + "\n"
                + "Propriétaire: " + proprietaire.getNom() + " " + proprietaire.getPrenom() + "\n"
                + "Emplacement: " + emplacement.getCodeEmplacement() + "\n"
                + "Statut: ACTIF\n"
                + "Verif: https://parking-mg.mg/ticket/" + reservation.getId();
    }

    public static String genererTicket(Reservation reservation) {
        try {
            // Générer un nom de fichier par défaut
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss");
            String nomFichier = "Ticket_Reservation_" + reservation.getId() + "_" + sdf.format(new Date()) + ".pdf";

            // Chemin par défaut (bureau de l'utilisateur)
            String cheminParDefaut = System.getProperty("user.home") + "/Desktop/" + nomFichier;

            // Appeler la méthode existante
            return genererTicketAvecChemin(reservation, cheminParDefaut);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
