package zad1;

import java.io.*;
import java.text.NumberFormat;
import java.util.*;

public class TravelData {
    private File dataDir;
    private List<TravelOffer> offers;

    public TravelData(File dataDir) {
        this.dataDir = dataDir;
        this.offers = new ArrayList<>();
        loadOffers();
    }

    private void loadOffers() {
        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null) return;

        for (File file : files) {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    parseLine(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void parseLine(String line) {
        String[] parts = line.split("\t");
        if (parts.length < 7) return;

        try {
            Locale sourceLocale = parseLocale(parts[0]);
            String country = parts[1];
            String departureDate = parts[2];
            String returnDate = parts[3];
            String location = parts[4];
            NumberFormat nf = NumberFormat.getInstance(sourceLocale);
            double price = nf.parse(parts[5]).doubleValue();
            String currency = parts[6];

            offers.add(new TravelOffer(sourceLocale, country, departureDate,
                    returnDate, location, price, currency));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Locale parseLocale(String localeStr) {
        if (localeStr.contains("_")) {
            String[] parts = localeStr.split("_");
            return new Locale(parts[0], parts[1]);
        }
        return new Locale(localeStr);
    }

    public List<String> getOffersDescriptionsList(String loc, String dateFormat) {
        Locale targetLocale = parseLocale(loc);
        NumberFormat nf = NumberFormat.getInstance(targetLocale);
        nf.setMinimumFractionDigits(1);
        nf.setMaximumFractionDigits(2);

        List<String> descriptions = new ArrayList<>();
        for (TravelOffer offer : offers) {
            descriptions.add(offer.getDescription(targetLocale, nf));
        }
        return descriptions;
    }

    public List<TravelOffer> getOffers() {
        return offers;
    }

    public static class TravelOffer {
        private Locale sourceLocale;
        private String country;
        private String departureDate;
        private String returnDate;
        private String location;
        private double price;
        private String currency;

        public TravelOffer(Locale sourceLocale, String country, String departureDate,
                           String returnDate, String location, double price, String currency) {
            this.sourceLocale = sourceLocale;
            this.country = country;
            this.departureDate = departureDate;
            this.returnDate = returnDate;
            this.location = location;
            this.price = price;
            this.currency = currency;
        }

        public String getDescription(Locale targetLocale, NumberFormat nf) {
            String translatedCountry = translateCountry(country, sourceLocale, targetLocale);
            String translatedLocation = translateLocation(location, sourceLocale, targetLocale);
            String formattedPrice = nf.format(price);

            return String.format("%s %s %s %s %s %s",
                    translatedCountry, departureDate, returnDate,
                    translatedLocation, formattedPrice, currency);
        }

        private String translateCountry(String country, Locale source, Locale target) {
            for (Locale locale : Locale.getAvailableLocales()) {
                if (locale.getDisplayCountry(source).equalsIgnoreCase(country)) {
                    return locale.getDisplayCountry(target);
                }
            }
            return country;
        }

        private String translateLocation(String location, Locale source, Locale target) {
            try {
                ResourceBundle bundle = ResourceBundle.getBundle("MessagesBundle", target);
                String sourceLang = source.getLanguage();
                String key = null;

                if (location.equalsIgnoreCase("morze") || location.equalsIgnoreCase("sea")) {
                    key = "sea";
                } else if (location.equalsIgnoreCase("jezioro") || location.equalsIgnoreCase("lake")) {
                    key = "lake";
                } else if (location.equalsIgnoreCase("góry") || location.equalsIgnoreCase("mountains")) {
                    key = "mountains";
                }

                if (key != null) {
                    return bundle.getString(key);
                }
            } catch (Exception e) {
            }
            return location;
        }

        public Locale getSourceLocale() { return sourceLocale; }
        public String getCountry() { return country; }
        public String getDepartureDate() { return departureDate; }
        public String getReturnDate() { return returnDate; }
        public String getLocation() { return location; }
        public double getPrice() { return price; }
        public String getCurrency() { return currency; }
    }
}