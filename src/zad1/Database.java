package zad1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class Database {
    private String url;
    private TravelData travelData;
    private Connection conn;

    public Database(String url, TravelData travelData) {
        this.url = url;
        this.travelData = travelData;
    }

    public void create() {
        try {
            conn = DriverManager.getConnection(url);
            Statement stmt = conn.createStatement();

            stmt.execute("DROP TABLE IF EXISTS offers");
            stmt.execute("CREATE TABLE offers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "source_locale TEXT," +
                    "country TEXT," +
                    "departure_date TEXT," +
                    "return_date TEXT," +
                    "location TEXT," +
                    "price REAL," +
                    "currency TEXT)");

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO offers VALUES (NULL, ?, ?, ?, ?, ?, ?, ?)");

            for (TravelData.TravelOffer offer : travelData.getOffers()) {
                ps.setString(1, offer.getSourceLocale().toString());
                ps.setString(2, offer.getCountry());
                ps.setString(3, offer.getDepartureDate());
                ps.setString(4, offer.getReturnDate());
                ps.setString(5, offer.getLocation());
                ps.setDouble(6, offer.getPrice());
                ps.setString(7, offer.getCurrency());
                ps.executeUpdate();
            }

            ps.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void showGui() {
        JFrame frame = new JFrame("Oferty wycieczek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 400);

        JPanel panel = new JPanel(new BorderLayout());

        JPanel top = new JPanel();
        JComboBox<String> combo = new JComboBox<>(new String[]{"pl_PL", "en_GB"});
        top.add(new JLabel("Język:"));
        top.add(combo);

        String[] cols = {"Kraj", "Wyjazd", "Powrót", "Miejsce", "Cena", "Waluta"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        updateTable(model, "pl_PL");

        combo.addActionListener(e -> {
            updateTable(model, (String) combo.getSelectedItem());
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        frame.add(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void updateTable(DefaultTableModel model, String localeStr) {
        model.setRowCount(0);

        Locale targetLocale = parseLocale(localeStr);
        NumberFormat nf = NumberFormat.getInstance(targetLocale);
        nf.setMinimumFractionDigits(1);
        nf.setMaximumFractionDigits(2);

        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM offers");

            while (rs.next()) {
                String sourceLocaleStr = rs.getString("source_locale");
                Locale sourceLocale = parseLocale(sourceLocaleStr);
                String country = rs.getString("country");
                String departureDate = rs.getString("departure_date");
                String returnDate = rs.getString("return_date");
                String location = rs.getString("location");
                double price = rs.getDouble("price");
                String currency = rs.getString("currency");

                String translatedCountry = translateCountry(country, sourceLocale, targetLocale);
                String translatedLocation = translateLocation(location, sourceLocale, targetLocale);
                String formattedPrice = nf.format(price);

                Object[] row = {translatedCountry, departureDate, returnDate,
                        translatedLocation, formattedPrice, currency};
                model.addRow(row);
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Locale parseLocale(String s) {
        String[] p = s.split("_");
        return p.length > 1 ? new Locale(p[0], p[1]) : new Locale(s);
    }

    private String translateCountry(String country, Locale src, Locale tgt) {
        for (Locale l : Locale.getAvailableLocales()) {
            if (l.getDisplayCountry(src).equalsIgnoreCase(country)) {
                return l.getDisplayCountry(tgt);
            }
        }
        return country;
    }

    private String translateLocation(String loc, Locale src, Locale tgt) {
        try {
            ResourceBundle bundle = ResourceBundle.getBundle("MessagesBundle", tgt);
            String key = null;

            if (loc.equalsIgnoreCase("morze") || loc.equalsIgnoreCase("sea")) {
                key = "sea";
            } else if (loc.equalsIgnoreCase("jezioro") || loc.equalsIgnoreCase("lake")) {
                key = "lake";
            } else if (loc.equalsIgnoreCase("góry") || loc.equalsIgnoreCase("mountains")) {
                key = "mountains";
            }

            if (key != null) {
                return bundle.getString(key);
            }
        } catch (Exception e) {
        }
        return loc;
    }
}