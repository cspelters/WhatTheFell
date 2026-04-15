import javax.swing.*;
import java.awt.*;

public class WhatTheFell extends JFrame {

    private JButton fetchButton;
    private JLabel imageLabel;
    private JComboBox<String> animalSelector; //das Dropdown-Menü

    public WhatTheFell() {
        setTitle("WhatTheFell 🐾");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //Panel oben für Button & Dropdown
        JPanel topPanel = new JPanel(); //unsichtbare Box, die mehrere Elemente nebeneinander gruppiert
        animalSelector = new JComboBox<>(new String[]{"🐱 Katze", "🐶 Hund", "🦊 Fuchs", "🦆 Ente"});
        topPanel.add(animalSelector);

        fetchButton = new JButton("Neues Tier \uD83D\uDC3E");
        topPanel.add(fetchButton); //fügt Elemente von links nach rechts ins Panel ein
        add(topPanel, BorderLayout.NORTH);

        //ActionListener - bringt Leben in den Button
            //"e ->" ist ein Lambda, Kurzschreibweise für "wenn das passiert, mach das"
        fetchButton.addActionListener(e -> { //alles in {} wird nach Button-klick ausgeführt
            imageLabel.setIcon(null);
            imageLabel.setText("Lade...");

            //API-Aufruf in eigenem Thread, damit GUI nicht einfriert
            new Thread(() -> {
                fetchAnimal();
            }).start();
        });

        //Platzhalter für das Bild in der Mitte
        imageLabel = new JLabel("Hier erscheint gleich ein Tier \uD83D\uDC3E", SwingConstants.CENTER);
        add(imageLabel, BorderLayout.CENTER);
    }
private void fetchAnimal(){
        try {
            //Je nach Auswahl die passende API verwenden
            String selected = (String) animalSelector.getSelectedItem();
            String urlString;

            if (selected.contains("Katze")) {
                urlString = "https://api.thecatapi.com/v1/images/search";
            } else if (selected.contains("Hund")) {
                urlString = "https://api.thedogapi.com/v1/images/search";
            } else if (selected.contains("Fuchs")) {
                urlString = "https://randomfox.ca/floof/";
            } else {
                urlString = "https://random-d.uk/api/random";
            }

            //Umwandeln in echtes URL-Objekt
            java.net.URL apiUrl = new java.net.URL(urlString);
            //eigentliche Verbindung zur API
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) apiUrl.openConnection();
            conn.setRequestMethod("GET");

            //Antwort der API lesen
                //"getInputStream()" - Datenstrom der reinkommt
            java.util.Scanner scanner = new java.util.Scanner(conn.getInputStream());
                //Auslesen & in "response" als String speichern
            String response = scanner.useDelimiter("\\A").next();
            //System.out.println(response);
            scanner.close();

            //Verschiedene APIs haben verschiedene JSON-Strukturen
            String imageURL;
            if (selected.contains("Fuchs")) {
                imageURL = response.split("\"image\":\"")[1].split("\"")[0];
                imageURL = imageURL.replace("\\/", "/"); //escaped Slashes bereinigen
            } else if (selected.contains("Ente")) {
                imageURL = response.split("\"url\":\"")[1].split("\"")[0];
                imageURL = imageURL.replace("http://", "https://"); //HTTP zu HTTPS
            } else {
                imageURL = response.split("\"url\":\"")[1].split("\"")[0];
            }

            //Bild herunterladen & anzeigen
            java.net.URL imgURL = new java.net.URL(imageURL);
            ImageIcon icon = new ImageIcon(imgURL); //Swing-Klasse, die Bild aus URL laden kann

            int origWidth = icon.getIconWidth();
            int origHeight = icon.getIconHeight();
            int maxWidth = 550;
            int maxHeight = 400;

            double ratio = Math.min((double) maxWidth / origWidth, (double) maxHeight / origHeight);
            int newWidth = (int) (origWidth * ratio);
            int newHeight = (int) (origHeight * ratio);

            //Bild skalieren damit es ins Fenster passt
            Image scaled = icon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            //getScaledInstance() - skaliert Bild, Image.SCALE_SMOOTH - sorgt für glatte Skalierung
            imageLabel.setIcon(new ImageIcon(scaled));
            imageLabel.setText(""); //entfernt "Lade..."-Text, sobald Bild erscheint


        } catch (Exception ex) {
            imageLabel.setText("Fehler beim Laden \uD83D\uDE22");
        }
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WhatTheFell().setVisible(true));
    }
}