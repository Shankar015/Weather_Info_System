import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.swing.*;
import javax.swing.border.*;
import org.json.JSONObject;

public class WeatherApp extends JFrame {

    private static final String API_KEY  = "76af321c37670821004fefcc94a47063";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    // ── Colors ──────────────────────────────────────────────────────────────
    private static final Color BG_TOP    = new Color(30, 60, 114);
    private static final Color BG_BOT    = new Color(42, 82, 152);
    private static final Color CARD_BG   = new Color(255, 255, 255, 40);
    private static final Color WHITE     = Color.WHITE;

    // ── UI Components ────────────────────────────────────────────────────────
    private JTextField cityField;
    private JLabel     cityLabel, conditionLabel, tempLabel;
    private JLabel     humidityVal, windVal, feelsVal;
    private JPanel     resultPanel;

    public WeatherApp() {
        setTitle("Weather Information System");
        setSize(480, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main gradient panel
        JPanel main = new GradientPanel();
        main.setLayout(new BorderLayout(0, 0));
        setContentPane(main);

        main.add(buildTopPanel(),    BorderLayout.NORTH);
        main.add(buildResultPanel(), BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Top search panel ─────────────────────────────────────────────────────
    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(30, 25, 15, 25));

        JLabel title = new JLabel("🌤  Weather App", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(WHITE);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);

        cityField = new JTextField("Enter city name...");
        cityField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        cityField.setForeground(Color.GRAY);
        cityField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(25, new Color(255,255,255,80)),
            new EmptyBorder(10, 18, 10, 18)
        ));
        cityField.setOpaque(false);
        cityField.setBackground(new Color(255, 255, 255, 60));

        // Clear placeholder on focus
        cityField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (cityField.getText().equals("Enter city name...")) {
                    cityField.setText("");
                    cityField.setForeground(WHITE);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (cityField.getText().isEmpty()) {
                    cityField.setText("Enter city name...");
                    cityField.setForeground(Color.GRAY);
                }
            }
        });

        // Search on Enter key
        cityField.addActionListener(e -> fetchWeather());

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchBtn.setBackground(new Color(255, 255, 255, 220));
        searchBtn.setForeground(BG_TOP);
        searchBtn.setFocusPainted(false);
        searchBtn.setBorder(new RoundBorder(25, new Color(255,255,255,150)));
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> fetchWeather());

        searchRow.add(cityField,  BorderLayout.CENTER);
        searchRow.add(searchBtn,  BorderLayout.EAST);

        top.add(title,     BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);
        return top;
    }

    // ── Result panel (shown after search) ────────────────────────────────────
    private JPanel buildResultPanel() {
        resultPanel = new JPanel();
        resultPanel.setOpaque(false);
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBorder(new EmptyBorder(10, 25, 25, 25));

        // City + country
        cityLabel = styledLabel("--", 28, Font.BOLD);
        cityLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Condition
        conditionLabel = styledLabel("Search a city to get weather", 15, Font.PLAIN);
        conditionLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Big temperature
        tempLabel = styledLabel("--", 72, Font.BOLD);
        tempLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Stats row
        JPanel statsRow = buildStatsRow();

        resultPanel.add(Box.createVerticalStrut(20));
        resultPanel.add(cityLabel);
        resultPanel.add(Box.createVerticalStrut(5));
        resultPanel.add(conditionLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(tempLabel);
        resultPanel.add(Box.createVerticalStrut(20));
        resultPanel.add(statsRow);

        return resultPanel;
    }

    // ── Stats cards row ───────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        humidityVal = new JLabel("--", SwingConstants.CENTER);
        windVal     = new JLabel("--", SwingConstants.CENTER);
        feelsVal    = new JLabel("--", SwingConstants.CENTER);

        row.add(buildCard("💧 Humidity",    humidityVal));
        row.add(buildCard("💨 Wind",        windVal));
        row.add(buildCard("🌡 Feels Like",  feelsVal));

        return row;
    }

    private JPanel buildCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(new Color(255, 255, 255, 40));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(16, new Color(255,255,255,60)),
            new EmptyBorder(14, 10, 14, 10)
        ));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(new Color(200, 220, 255));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(WHITE);

        card.add(titleLbl,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ── Known countries ───────────────────────────────────────────────────────
    private static final java.util.Set<String> COUNTRIES = new java.util.HashSet<>(java.util.Arrays.asList(
        "afghanistan","albania","algeria","andorra","angola","argentina","armenia","australia",
        "austria","azerbaijan","bahamas","bahrain","bangladesh","belarus","belgium","belize",
        "benin","bhutan","bolivia","bosnia","botswana","brazil","brunei","bulgaria","burkina",
        "burundi","cambodia","cameroon","canada","chad","chile","china","colombia","comoros",
        "congo","croatia","cuba","cyprus","czechia","denmark","djibouti","dominica","ecuador",
        "egypt","elsalvador","eritrea","estonia","ethiopia","fiji","finland","france","gabon",
        "gambia","georgia","germany","ghana","greece","grenada","guatemala","guinea","guyana",
        "haiti","honduras","hungary","iceland","india","indonesia","iran","iraq","ireland",
        "israel","italy","jamaica","japan","jordan","kazakhstan","kenya","kuwait","kyrgyzstan",
        "laos","latvia","lebanon","lesotho","liberia","libya","liechtenstein","lithuania",
        "luxembourg","madagascar","malawi","malaysia","maldives","mali","malta","mauritania",
        "mauritius","mexico","moldova","monaco","mongolia","montenegro","morocco","mozambique",
        "myanmar","namibia","nepal","netherlands","newzealand","nicaragua","niger","nigeria",
        "norway","oman","pakistan","panama","paraguay","peru","philippines","poland","portugal",
        "qatar","romania","russia","rwanda","samoa","senegal","serbia","singapore","slovakia",
        "slovenia","somalia","southafrica","southkorea","spain","srilanka","sudan","sweden",
        "switzerland","syria","taiwan","tajikistan","tanzania","thailand","togo","tunisia",
        "turkey","turkmenistan","uganda","ukraine","unitedarabemirates","uae","uk",
        "unitedkingdom","unitedstates","usa","uruguay","uzbekistan","venezuela","vietnam",
        "yemen","zambia","zimbabwe"
    ));

    // ── Known Indian states ───────────────────────────────────────────────────
    private static final java.util.Set<String> STATES = new java.util.HashSet<>(java.util.Arrays.asList(
        "andhra pradesh","arunachal pradesh","assam","bihar","chhattisgarh","goa","gujarat",
        "haryana","himachal pradesh","jharkhand","karnataka","kerala","madhya pradesh",
        "maharashtra","manipur","meghalaya","mizoram","nagaland","odisha","punjab","rajasthan",
        "sikkim","tamil nadu","telangana","tripura","uttar pradesh","uttarakhand","west bengal",
        "delhi","jammu","kashmir","ladakh","puducherry","chandigarh","andaman","nicobar",
        "dadra","lakshadweep","california","texas","florida","newyork","illinois","ohio",
        "georgia","northcarolina","michigan","virginia","washington","arizona","massachusetts",
        "tennessee","indiana","missouri","maryland","wisconsin","colorado","minnesota",
        "southcarolina","alabama","louisiana","kentucky","oregon","oklahoma","connecticut",
        "utah","iowa","nevada","arkansas","mississippi","kansas","newmexico","nebraska",
        "idaho","westvirginia","hawaii","newhamshire","maine","rhodeisland","montana",
        "delaware","southdakota","northdakota","alaska","vermont","wyoming"
    ));

    // ── Check if input is a country or state ──────────────────────────────────
    private String getNotCityReason(String input) {
        String lower = input.toLowerCase().replaceAll("\\s+", " ").trim();
        String noSpace = lower.replaceAll("\\s+", "");
        if (COUNTRIES.contains(lower) || COUNTRIES.contains(noSpace))
            return "\"" + input + "\" is a country, not a city.";
        if (STATES.contains(lower) || STATES.contains(noSpace))
            return "\"" + input + "\" is a state, not a city.";
        return null;
    }

    // ── Fetch weather from API ────────────────────────────────────────────────
    private void fetchWeather() {
        String city = cityField.getText().trim();
        if (city.isEmpty() || city.equals("Enter city name...")) {
            showError("Please enter a city name.");
            return;
        }
        // Check if input is a known country or state
        String reason = getNotCityReason(city);
        if (reason != null) {
            showError(reason);
            return;
        }
        // Reject if contains comma or digits
        if (city.contains(",") || city.matches(".*\\d.*")) {
            showError("Enter city name only. (e.g. Mumbai, London)");
            return;
        }

        // Show loading state
        conditionLabel.setText("Fetching weather...");
        tempLabel.setText("--");
        cityLabel.setText("--");
        humidityVal.setText("--");
        windVal.setText("--");
        feelsVal.setText("--");

        // Run API call on background thread so UI doesn't freeze
        SwingWorker<JSONObject, Void> worker = new SwingWorker<>() {
            String errorMsg = null;

            @Override
            protected JSONObject doInBackground() throws Exception {
                String urlString = BASE_URL
                    + "?q="    + URLEncoder.encode(city, StandardCharsets.UTF_8)
                    + "&appid=" + API_KEY
                    + "&units=metric";

                HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int code = conn.getResponseCode();
                if (code == 404) { errorMsg = "City \"" + city + "\" not found."; return null; }
                if (code == 401) { errorMsg = "Invalid API key.";                 return null; }
                if (code != 200) { errorMsg = "Server error: " + code;            return null; }

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                );
                StringBuilder sb = new StringBuilder();
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null && count++ < 100) sb.append(line);
                reader.close();
                conn.disconnect();
                return new JSONObject(sb.toString());
            }

            @Override
            protected void done() {
                try {
                    if (errorMsg != null) { showError(errorMsg); return; }
                    JSONObject json = get();
                    if (json == null)     { showError("No data received."); return; }

                    String name      = json.getString("name");
                    String country   = json.getJSONObject("sys").getString("country");
                    double temp      = json.getJSONObject("main").getDouble("temp");
                    double feelsLike = json.getJSONObject("main").getDouble("feels_like");
                    int    humidity  = json.getJSONObject("main").getInt("humidity");
                    double wind      = json.getJSONObject("wind").getDouble("speed");
                    String condition = json.getJSONArray("weather").getJSONObject(0).getString("description");

                    cityLabel.setText(name + ", " + country);
                    conditionLabel.setText(capitalize(condition));
                    tempLabel.setText(String.format("%.0f°C", temp));
                    humidityVal.setText(humidity + "%");
                    windVal.setText(String.format("%.1f m/s", wind));
                    feelsVal.setText(String.format("%.0f°C", feelsLike));

                } catch (Exception ex) {
                    showError("Error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showError(String msg) {
        cityLabel.setText("Oops!");
        conditionLabel.setText(msg);
        tempLabel.setText("--");
        humidityVal.setText("--");
        windVal.setText("--");
        feelsVal.setText("--");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JLabel styledLabel(String text, int size, int style) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(WHITE);
        return lbl;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        String[] words = text.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words)
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
        return sb.toString().trim();
    }

    // ── Gradient background panel ─────────────────────────────────────────────
    static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // ── Rounded border ────────────────────────────────────────────────────────
    static class RoundBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        RoundBorder(int radius, Color color) { this.radius = radius; this.color = color; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WeatherApp::new);
    }
}
