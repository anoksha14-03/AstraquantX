import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Interactive NIFTY 50 dashboard with Risk Management.
 *
 * Requires Candle class fields:
 * date, open, high, low, close and volume.
 */
public class NiftyDashboard {

    private static final Color BG = new Color(15, 20, 29);
    private static final Color SIDEBAR = new Color(19, 26, 37);
    private static final Color PANEL = new Color(25, 34, 47);
    private static final Color CARD = new Color(31, 42, 57);
    private static final Color BORDER = new Color(48, 62, 80);
    private static final Color TEXT = new Color(235, 241, 248);
    private static final Color MUTED = new Color(145, 160, 178);
    private static final Color BLUE = new Color(63, 130, 246);
    private static final Color CYAN = new Color(52, 211, 210);
    private static final Color GREEN = new Color(34, 197, 126);
    private static final Color RED = new Color(248, 91, 105);
    private static final Color PURPLE = new Color(171, 140, 255);
    private static final Color AMBER = new Color(245, 181, 65);

    private static final Font NORMAL =
            new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BOLD =
            new Font("Segoe UI", Font.BOLD, 13);
    private static final Font TITLE =
            new Font("Segoe UI", Font.BOLD, 25);

    private NiftyDashboard() { }

    public static void showDashboard(
            String date, String trend, String signal, double[] probabilities,
            double ema12, double ema26, double rsi, double macd,
            double signalLine, double macdHistogram,
            double randomForestAccuracy, double svmAccuracy,
            double logisticAccuracy) {

        showDashboard(date, trend, signal, probabilities, ema12, ema26,
                rsi, macd, signalLine, macdHistogram,
                randomForestAccuracy, svmAccuracy, logisticAccuracy, null);
    }

    public static void showDashboard(
            String date, String trend, String signal, double[] probabilities,
            double ema12, double ema26, double rsi, double macd,
            double signalLine, double macdHistogram,
            double randomForestAccuracy, double svmAccuracy,
            double logisticAccuracy, final List<Candle> marketData) {

        SwingUtilities.invokeLater(() -> buildDashboard(
                date, trend, signal, probabilities, ema12, ema26,
                rsi, macd, signalLine, macdHistogram,
                randomForestAccuracy, svmAccuracy, logisticAccuracy,
                marketData));
    }

    private static void buildDashboard(
            String date, String trend, String signal, double[] probabilities,
            double ema12, double ema26, double rsi, double macd,
            double signalLine, double macdHistogram,
            double rf, double svm, double logistic,
            List<Candle> marketData) {

        final List<Candle> data = marketData == null
                ? new ArrayList<>() : new ArrayList<>(marketData);

        JFrame frame =
                new JFrame("NIFTY 50 | AI Prediction & Analytics");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1440, 1370);
        frame.setMinimumSize(new Dimension(1120, 1150));
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(27, 76, 139));
        header.setBorder(new EmptyBorder(17, 25, 17, 25));

        JLabel brand = label(
                "◆  NIFTY 50   /   AI MARKET INTELLIGENCE",
                Color.WHITE, new Font("Segoe UI", Font.BOLD, 19));

        JLabel status = label(
                "●  DASHBOARD READY",
                new Color(220, 245, 255), BOLD);

        header.add(brand, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(218, 0));
        sidebar.setBorder(new EmptyBorder(25, 14, 20, 14));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel menuLabel = label("WORKSPACE", MUTED, BOLD);
        menuLabel.setBorder(new EmptyBorder(0, 10, 17, 0));
        sidebar.add(menuLabel);

        CardLayout cardLayout = new CardLayout();
        JPanel pages = new JPanel(cardLayout);
        pages.setBackground(BG);

        JPanel overview = createOverviewPage(
                date, trend, signal, probabilities,
                ema12, ema26, rsi, macd, signalLine, macdHistogram,
                rf, svm, logistic, data);

        JPanel market = createMarketPage(data);
        JPanel models = createModelPage(trend, signal, rf, svm, logistic);

        JPanel indicators = createIndicatorsPage(
                ema12, ema26, rsi, macd, signalLine, macdHistogram);

        JPanel risk = createRiskPage(data);
        JPanel settings = createSettingsPage(frame, data);

        pages.add(overview, "Overview");
        pages.add(market, "Market Data");
        pages.add(models, "Model Analysis");
        pages.add(indicators, "Indicators");
        pages.add(risk, "Risk Management");
        pages.add(settings, "Project Info");

        String[] names = {
                "Overview", "Market Data", "Model Analysis",
                "Indicators", "Risk Management", "Project Info"
        };

        String[] icons = {"⌂", "▥", "▤", "◷", "⚠", "⚙"};

        List<JButton> navButtons = new ArrayList<>();
        JLabel currentPage = label("OVERVIEW", Color.WHITE, BOLD);

        for (int i = 0; i < names.length; i++) {
            final String pageName = names[i];
            JButton button = navButton(icons[i] + "    " + names[i]);

            navButtons.add(button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));

            button.addActionListener(e -> {
                cardLayout.show(pages, pageName);
                currentPage.setText(pageName.toUpperCase());

                for (JButton b : navButtons) {
                    b.setBackground(SIDEBAR);
                    b.setForeground(new Color(190, 202, 216));
                }

                button.setBackground(new Color(37, 82, 139));
                button.setForeground(Color.WHITE);
            });
        }

        navButtons.get(0).setBackground(new Color(37, 82, 139));
        navButtons.get(0).setForeground(Color.WHITE);

        sidebar.add(Box.createVerticalGlue());

        JLabel sideNote = label(
                "<html><center>NIFTY 50<br>Machine Learning<br>"
                        + "Prediction System</center></html>",
                MUTED, new Font("Segoe UI", Font.PLAIN, 11));

        sideNote.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(sideNote);

        JPanel topLine = new JPanel(new BorderLayout());
        topLine.setOpaque(false);

        topLine.add(label("DASHBOARD WORKSPACE", MUTED,
                new Font("Segoe UI", Font.BOLD, 11)), BorderLayout.WEST);

        topLine.add(currentPage, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(20, 22, 16, 22));
        content.add(topLine, BorderLayout.NORTH);
        content.add(pages, BorderLayout.CENTER);

        JLabel footer = label(
                "NIFTY 50 AI PREDICTOR     •     "
                        + "Academic machine-learning prototype",
                MUTED, new Font("Segoe UI", Font.PLAIN, 11));

        footer.setBorder(new EmptyBorder(8, 22, 12, 22));

        root.add(header, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setVisible(true);
    }

    // ============================================================
    // OVERVIEW PAGE
    // ============================================================

    private static JPanel createOverviewPage(
            String date, String trend, String signal, double[] probabilities,
            double ema12, double ema26, double rsi, double macd,
            double signalLine, double histogram, double rf, double svm,
            double logistic, List<Candle> data) {

        JPanel page = pagePanel();

        JLabel title = label("Dashboard Overview", TEXT, TITLE);
        JLabel dateLabel =
                label("Latest data date: " + safe(date), MUTED, NORMAL);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(title, BorderLayout.WEST);
        heading.add(dateLabel, BorderLayout.EAST);

        PriceChart chart = new PriceChart(data);

        JPanel chartPanel = panel("NIFTY 50  /  CLOSING PRICE");
        chartPanel.setLayout(new BorderLayout(8, 8));
        chartPanel.setPreferredSize(new Dimension(900, 820));

        JPanel chartToolbar = new JPanel(new BorderLayout());
        chartToolbar.setOpaque(false);

        double latest = lastClose(data);

        chartToolbar.add(label(
                data.isEmpty() ? "Historical data unavailable"
                        : "Latest close  " + money(latest),
                CYAN, BOLD), BorderLayout.WEST);

        JPanel rangeButtons =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rangeButtons.setOpaque(false);

        String[] ranges = {"1M", "3M", "6M", "1Y", "ALL"};

        for (String range : ranges) {
            JButton b = smallButton(range);
            b.addActionListener(e -> chart.setRange(range));
            rangeButtons.add(b);
        }

        chartToolbar.add(rangeButtons, BorderLayout.EAST);
        chartPanel.add(chartToolbar, BorderLayout.NORTH);
        chartPanel.add(chart, BorderLayout.CENTER);

        JPanel prediction = panel("CLASS PROBABILITIES");
        prediction.setLayout(new GridLayout(2, 1, 7, 7));

        prediction.add(metricCard(
                "BULLISH", probability(probabilities, 0),
                GREEN, "Bullish probability",
                "Probability value at index 0, displayed as a percentage."));

        prediction.add(metricCard(
                "BEARISH", probability(probabilities, 1),
                RED, "Bearish probability",
                "Probability value at index 1, displayed as a percentage."));

        JPanel tech = panel("TECHNICAL INDICATORS");
        tech.setLayout(new GridLayout(3, 2, 7, 7));

        tech.add(metricCard(
                "EMA 12", number(ema12), CYAN, "EMA 12",
                "12-period Exponential Moving Average."));

        tech.add(metricCard(
                "EMA 26", number(ema26), CYAN, "EMA 26",
                "26-period Exponential Moving Average."));

        tech.add(metricCard(
                "RSI 14", number(rsi), PURPLE, "RSI 14",
                "Relative Strength Index. Commonly interpreted on a 0–100 scale."));

        tech.add(metricCard(
                "MACD", number(macd), BLUE, "MACD",
                "Moving Average Convergence Divergence value."));

        tech.add(metricCard(
                "SIGNAL LINE", number(signalLine), BLUE, "Signal line",
                "Smoothed MACD value."));

        tech.add(metricCard(
                "MACD HISTOGRAM", number(histogram),
                histogram >= 0 ? GREEN : RED, "MACD histogram",
                "Difference between MACD and its signal line."));

        JPanel finance = panel("PAPER-TRADING PERFORMANCE");
        finance.setLayout(new GridLayout(3, 1, 7, 7));

        double netProfit = netProfitPerUnit(data);
        double roi = roiPercent(data);
        double profitRatio = profitFactor(data);

        finance.add(metricCard(
                "NET PROFIT (1 UNIT)",
                Double.isFinite(netProfit) ? "₹" + money(netProfit) : "N/A",
                netProfit >= 0 ? GREEN : RED,
                "Net profit",
                "Buy-and-hold result for one unit: latest valid closing price "
                        + "minus the first valid closing price. This is a simple "
                        + "historical illustration, not a simulated trading strategy; "
                        + "brokerage, taxes and slippage are excluded."));

        finance.add(metricCard(
                "ROI", accuracy(roi),
                roi >= 0 ? GREEN : RED,
                "Return on investment (ROI)",
                "ROI = (net profit per unit / first valid closing price) × 100. "
                        + "It uses one unit bought at the first available close and "
                        + "valued at the latest available close."));

        finance.add(metricCard(
                "PROFIT RATIO (PROFIT FACTOR)",
                Double.isFinite(profitRatio)
                        ? (profitRatio == Double.MAX_VALUE ? "∞" : number(profitRatio))
                        : "N/A",
                profitRatio >= 1.0 ? GREEN : RED,
                "Profit ratio / profit factor",
                "Profit factor = sum of all positive close-to-close changes / "
                        + "absolute sum of all negative close-to-close changes. "
                        + "Above 1 means gross gains exceeded gross losses. "
                        + "This is calculated from historical daily closes and "
                        + "does not include transaction costs."));

        JPanel model = panel("MODEL ACCURACY");
        model.setLayout(new GridLayout(3, 1, 7, 7));

        model.add(metricCard(
                "RANDOM FOREST", accuracy(rf), CYAN,
                "Random Forest accuracy",
                "WEKA percentage correctly classified on the test set."));

        model.add(metricCard(
                "SVM", accuracy(svm), GREEN,
                "SVM accuracy",
                "WEKA percentage correctly classified on the test set."));

        model.add(metricCard(
                "LOGISTIC REGRESSION", accuracy(logistic), PURPLE,
                "Logistic Regression accuracy",
                "WEKA percentage correctly classified on the test set."));

        // NEW: RISK MANAGEMENT SUMMARY CARD
        JPanel riskSummary = panel("RISK MANAGEMENT");
        riskSummary.setLayout(new GridLayout(2, 1, 7, 7));

        double volatility = calculateVolatility(data);
        String riskLevel = getRiskLevel(volatility);

        riskSummary.add(metricCard(
                "RISK LEVEL",
                riskLevel,
                getRiskColor(riskLevel),
                "Historical risk level",
                "Risk classification based on annualized historical volatility. "
                        + "Thresholds are illustrative."));

        riskSummary.add(metricCard(
                "ANNUALIZED VOLATILITY",
                Double.isFinite(volatility)
                        ? String.format("%.2f%%", volatility) : "N/A",
                getRiskColor(riskLevel),
                "Historical volatility",
                "Annualized standard deviation of daily logarithmic returns."));

        JPanel lower = new JPanel(new GridLayout(1, 5, 10, 0));
        lower.setOpaque(false);
        lower.add(prediction);
        lower.add(tech);
        lower.add(model);
        lower.add(finance);
        lower.add(riskSummary);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(heading, BorderLayout.NORTH);
        center.add(chartPanel, BorderLayout.CENTER);
        center.add(lower, BorderLayout.SOUTH);

        page.add(center, BorderLayout.CENTER);
        return page;
    }

    // ============================================================
    // RISK MANAGEMENT PAGE - NEW
    // ============================================================

    private static JPanel createRiskPage(List<Candle> data) {

        JPanel page = pagePanel();

        JLabel title = label("Risk Management & Safety", TEXT, TITLE);
        JLabel subtitle = label(
                "Monitor historical market volatility and understand system limitations.",
                MUTED, NORMAL);

        page.add(vertical(title, subtitle), BorderLayout.NORTH);

        double volatility = calculateVolatility(data);
        String risk = getRiskLevel(volatility);

        JPanel riskPanel = panel("CURRENT HISTORICAL RISK ASSESSMENT");
        riskPanel.setLayout(new GridLayout(1, 3, 12, 12));

        riskPanel.add(metricCard(
                "RISK LEVEL",
                risk,
                getRiskColor(risk),
                "Risk classification",
                "Based on annualized historical volatility."));

        riskPanel.add(metricCard(
                "ANNUALIZED VOLATILITY",
                Double.isFinite(volatility)
                        ? String.format("%.2f%%", volatility) : "N/A",
                getRiskColor(risk),
                "Historical volatility",
                "Measures variation in historical daily returns."));

        riskPanel.add(metricCard(
                "DATA RECORDS",
                String.valueOf(data == null ? 0 : data.size()),
                CYAN,
                "Available records",
                "Number of historical market records supplied."));

        JPanel safety = panel("SAFETY MEASURES");
        safety.setLayout(new BoxLayout(safety, BoxLayout.Y_AXIS));

        addInfo(safety,
                "Prediction Awareness: Model predictions are estimates and are not guaranteed outcomes.");

        addInfo(safety,
                "Volatility Monitoring: Historical volatility helps identify changes in market variability.");

        addInfo(safety,
                "Model Comparison: Random Forest, SVM and Logistic Regression provide multiple model perspectives.");

        addInfo(safety,
                "Data Reliability: Predictions depend on the quality, completeness and availability of historical data.");

        addInfo(safety,
                "No Automatic Trading: The system provides analysis and does not execute real trades.");

        addInfo(safety,
                "Risk Awareness: Market uncertainty and possible losses should always be considered.");

        addInfo(safety,
                "Transaction Costs: Brokerage, taxes and slippage are not included in the historical performance metrics.");

        JPanel explanation = panel("RISK LEVEL INTERPRETATION");
        explanation.setLayout(new BoxLayout(explanation, BoxLayout.Y_AXIS));

        addRiskInfo(explanation, "LOW RISK",
                "Historical annualized volatility below 15%.",
                GREEN);

        addRiskInfo(explanation, "MODERATE RISK",
                "Historical annualized volatility from 15% to below 25%.",
                AMBER);

        addRiskInfo(explanation, "HIGH RISK",
                "Historical annualized volatility of 25% or higher.",
                RED);

        JLabel note = label(
                "<html><div style='width:850px'>"
                        + "IMPORTANT: These thresholds are illustrative "
                        + "classification values for this academic project. "
                        + "Historical volatility does not predict future risk "
                        + "and should not be treated as a guarantee of market behaviour."
                        + "</div></html>",
                MUTED, NORMAL);

        note.setBorder(new EmptyBorder(10, 8, 5, 8));

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 12));
        center.setOpaque(false);
        center.add(riskPanel);
        center.add(safety);
        center.add(explanation);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(note, BorderLayout.CENTER);

        page.add(center, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        return page;
    }

    private static void addRiskInfo(
            JPanel panel, String heading, String description, Color color) {

        JLabel h = label("●  " + heading, color, BOLD);
        JLabel d = label("     " + description, TEXT, NORMAL);

        h.setBorder(new EmptyBorder(6, 8, 3, 8));
        d.setBorder(new EmptyBorder(2, 8, 7, 8));

        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(h);
        panel.add(d);
    }

    private static double calculateVolatility(List<Candle> data) {

        if (data == null || data.size() < 3) {
            return Double.NaN;
        }

        List<Double> returns = new ArrayList<>();

        double previous = Double.NaN;

        for (Candle c : data) {
            if (!valid(c)) {
                continue;
            }

            if (Double.isFinite(previous)) {
                double dailyReturn = Math.log(c.close / previous);

                if (Double.isFinite(dailyReturn)) {
                    returns.add(dailyReturn);
                }
            }

            previous = c.close;
        }

        if (returns.size() < 2) {
            return Double.NaN;
        }

        double mean = 0.0;

        for (double r : returns) {
            mean += r;
        }

        mean /= returns.size();

        double variance = 0.0;

        for (double r : returns) {
            variance += Math.pow(r - mean, 2);
        }

        variance /= (returns.size() - 1);

        return Math.sqrt(variance * 252.0) * 100.0;
    }

    private static String getRiskLevel(double volatility) {

        if (!Double.isFinite(volatility)) {
            return "UNAVAILABLE";
        }

        if (volatility < 15.0) {
            return "LOW";
        }

        if (volatility < 25.0) {
            return "MODERATE";
        }

        return "HIGH";
    }

    private static Color getRiskColor(String risk) {

        if ("LOW".equals(risk)) {
            return GREEN;
        }

        if ("MODERATE".equals(risk)) {
            return AMBER;
        }

        if ("HIGH".equals(risk)) {
            return RED;
        }

        return MUTED;
    }

    // ============================================================
    // MARKET DATA PAGE
    // ============================================================

    private static JPanel createMarketPage(List<Candle> data) {
        JPanel page = pagePanel();

        JLabel title = label("Historical Market Data", TEXT, TITLE);
        JLabel subtitle = label(
                "Select a row to inspect its OHLCV values. "
                        + "Click a column heading to sort.",
                MUTED, NORMAL);

        JPanel heading = vertical(title, subtitle);

        String[] columns = {
                "Date", "Open", "High", "Low", "Close", "Volume"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        for (Candle c : data) {
            if (c != null) {
                model.addRow(new Object[]{
                        safe(c.date), number(c.open), number(c.high),
                        number(c.low), number(c.close),
                        String.valueOf(c.volume)
                });
            }
        }

        JTable table = new JTable(model);
        styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(new LineBorder(BORDER, 1, true));

        JPanel detail = panel("SELECTED RECORD");
        detail.setLayout(new BorderLayout());

        JLabel detailText = label(
                "Click any market-data row to see its details here.",
                MUTED, NORMAL);

        detailText.setBorder(new EmptyBorder(12, 8, 12, 8));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() >= 0) {

                int row = table.convertRowIndexToModel(
                        table.getSelectedRow());

                detailText.setText(
                        "<html><b>" + model.getValueAt(row, 0)
                                + "</b> &nbsp; | &nbsp; Open: "
                                + model.getValueAt(row, 1)
                                + " &nbsp; High: "
                                + model.getValueAt(row, 2)
                                + " &nbsp; Low: "
                                + model.getValueAt(row, 3)
                                + " &nbsp; Close: "
                                + model.getValueAt(row, 4)
                                + " &nbsp; Volume: "
                                + model.getValueAt(row, 5)
                                + "</html>");
            }
        });

        detail.add(detailText, BorderLayout.CENTER);

        JPanel summary = new JPanel(new GridLayout(1, 2, 12, 0));
        summary.setOpaque(false);

        summary.add(metricCard(
                "TOTAL RECORDS", String.valueOf(data.size()),
                CYAN, "Dataset size",
                "Number of Candle records supplied to the dashboard."));

        summary.add(metricCard(
                "AVAILABLE FIELDS", "6 OHLCV FIELDS",
                GREEN, "Dataset columns",
                "Date, Open, High, Low, Close and Volume."));

        page.add(heading, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(detail, BorderLayout.CENTER);
        bottom.add(summary, BorderLayout.SOUTH);

        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    // ============================================================
    // MODEL ANALYSIS PAGE
    // ============================================================

    private static JPanel createModelPage(
            String trend, String signal,
            double rf, double svm, double logistic) {

        JPanel page = pagePanel();

        page.add(vertical(
                label("Machine Learning Analysis", TEXT, TITLE),
                label("Compare the three trained classifiers. "
                        + "Select a bar for details.", MUTED, NORMAL)),
                BorderLayout.NORTH);

        AccuracyChart chart = new AccuracyChart(rf, svm, logistic);

        JPanel chartPanel = panel("MODEL ACCURACY COMPARISON");
        chartPanel.setLayout(new BorderLayout());
        chartPanel.add(chart, BorderLayout.CENTER);

        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setOpaque(false);

        cards.add(metricCard(
                "RANDOM FOREST", accuracy(rf), CYAN,
                "Random Forest", "Ensemble of decision trees."));

        cards.add(metricCard(
                "SUPPORT VECTOR MACHINE", accuracy(svm), GREEN,
                "Support Vector Machine",
                "Classifier implemented by WEKA's SMO class."));

        cards.add(metricCard(
                "LOGISTIC REGRESSION", accuracy(logistic), PURPLE,
                "Logistic Regression",
                "Probability-based classification model."));

        JPanel prediction = panel("LATEST CLASSIFICATION");
        prediction.setLayout(new GridLayout(1, 2, 12, 0));

        prediction.add(metricCard(
                "PREDICTED CLASS", safe(trend), trendColor(trend),
                "Predicted class",
                "Classification result passed into this dashboard."));

        prediction.add(metricCard(
                "GENERATED SIGNAL", safe(signal), BLUE,
                "Generated signal",
                "Signal passed into this dashboard."));

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 10));
        bottom.setOpaque(false);
        bottom.add(cards);
        bottom.add(prediction);

        page.add(chartPanel, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);

        return page;
    }

    // ============================================================
    // TECHNICAL INDICATORS PAGE
    // ============================================================

    private static JPanel createIndicatorsPage(
            double ema12, double ema26, double rsi,
            double macd, double signalLine, double histogram) {

        JPanel page = pagePanel();

        page.add(vertical(
                label("Technical Indicators", TEXT, TITLE),
                label("Click any indicator card to read what it represents.",
                        MUTED, NORMAL)),
                BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 13, 13));
        grid.setOpaque(false);

        grid.add(metricCard(
                "EMA 12", number(ema12), CYAN, "EMA 12",
                "A 12-period Exponential Moving Average. "
                        + "Recent prices receive more weight."));

        grid.add(metricCard(
                "EMA 26", number(ema26), CYAN, "EMA 26",
                "A 26-period Exponential Moving Average. "
                        + "Often compared with EMA 12."));

        grid.add(metricCard(
                "RSI 14", number(rsi), PURPLE, "RSI 14",
                "Relative Strength Index, a momentum indicator "
                        + "commonly shown from 0 to 100."));

        grid.add(metricCard(
                "MACD", number(macd), BLUE, "MACD",
                "Moving Average Convergence Divergence. "
                        + "It compares shorter and longer EMAs."));

        grid.add(metricCard(
                "SIGNAL LINE", number(signalLine), BLUE, "Signal line",
                "A smoothed average of the MACD line."));

        grid.add(metricCard(
                "MACD HISTOGRAM", number(histogram),
                histogram >= 0 ? GREEN : RED,
                "MACD histogram",
                "The difference between the MACD line "
                        + "and its signal line."));

        page.add(grid, BorderLayout.CENTER);

        JPanel note = panel("HOW TO READ THESE VALUES");
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));

        addInfo(note,
                "EMA: gives more weight to recent prices than older prices.");
        addInfo(note,
                "RSI: measures momentum; interpretation depends on context.");
        addInfo(note,
                "MACD: helps examine momentum and possible trend changes.");
        addInfo(note,
                "These indicators are analytical inputs, not guarantees "
                        + "of future movement.");

        page.add(note, BorderLayout.SOUTH);
        return page;
    }

    // ============================================================
    // PROJECT INFORMATION PAGE
    // ============================================================

    private static JPanel createSettingsPage(
            JFrame owner, List<Candle> data) {

        JPanel page = pagePanel();

        page.add(vertical(
                label("Project Information", TEXT, TITLE),
                label("System details and useful dashboard actions.",
                        MUTED, NORMAL)),
                BorderLayout.NORTH);

        JPanel details = panel("SYSTEM DETAILS");
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        addInfo(details, "Project: NIFTY 50 AI Prediction System");
        addInfo(details, "Programming language: Java");
        addInfo(details, "Machine-learning library: WEKA");
        addInfo(details, "Interface: Java Swing");
        addInfo(details, "Input: Historical NIFTY 50 CSV data");
        addInfo(details, "Prediction type: Trend classification");
        addInfo(details, "Technical features: EMA, RSI and MACD");

        JPanel actions = panel("QUICK ACTIONS");
        actions.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));

        JButton export = actionButton("Export market data");
        export.addActionListener(e -> exportCsv(owner, data));

        JButton about = actionButton("About this project");
        about.addActionListener(e -> JOptionPane.showMessageDialog(
                owner,
                "NIFTY 50 AI Prediction System\n"
                        + "Academic machine-learning prototype\n"
                        + "Uses Java Swing and WEKA.",
                "About", JOptionPane.INFORMATION_MESSAGE));

        JButton close = actionButton("Close dashboard");
        close.addActionListener(e -> owner.dispose());

        actions.add(export);
        actions.add(about);
        actions.add(close);

        JPanel warning = panel("IMPORTANT NOTE");
        warning.setLayout(new BorderLayout());

        JLabel note = label(
                "<html><div style='width:650px'>"
                        + "This project is an academic machine-learning "
                        + "prototype. Its predictions are based on historical "
                        + "data and do not guarantee future market movements. "
                        + "It is intended for educational demonstration, "
                        + "not as a real-world trading recommendation."
                        + "</div></html>",
                MUTED, NORMAL);

        note.setBorder(new EmptyBorder(12, 8, 12, 8));
        warning.add(note, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(3, 1, 0, 12));
        center.setOpaque(false);
        center.add(details);
        center.add(actions);
        center.add(warning);

        page.add(center, BorderLayout.CENTER);
        return page;
    }

    // ============================================================
    // INTERACTIVE PRICE CHART
    // ============================================================

    @SuppressWarnings("serial")
    private static class PriceChart extends JPanel {

        private final List<Candle> allData;
        private List<Candle> visibleData = new ArrayList<>();

        private String selectedRange = "ALL";
        private int hoverIndex = -1;
        private int selectedIndex = -1;

        private final int left = 78;
        private final int right = 28;
        private final int top = 24;
        private final int bottom = 48;

        PriceChart(List<Candle> data) {
            allData = data == null
                    ? new ArrayList<>() : new ArrayList<>(data);

            setBackground(PANEL);
            setPreferredSize(new Dimension(850, 780));
            setToolTipText(" ");

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());

                    if (idx != hoverIndex) {
                        hoverIndex = idx;
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoverIndex = -1;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedIndex = indexAt(e.getX(), e.getY());

                    if (selectedIndex >= 0
                            && selectedIndex < visibleData.size()) {

                        Candle c = visibleData.get(selectedIndex);

                        JOptionPane.showMessageDialog(
                                PriceChart.this,
                                candleDetails(c),
                                "Selected market point",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            });

            setRange("ALL");
        }

        void setRange(String range) {
            selectedRange = range;

            int count = allData.size();
            int limit;

            switch (range) {
                case "1M": limit = 22; break;
                case "3M": limit = 66; break;
                case "6M": limit = 132; break;
                case "1Y": limit = 252; break;
                default: limit = count;
            }

            int start = Math.max(0, count - limit);
            visibleData = new ArrayList<>();

            for (int i = start; i < count; i++) {
                Candle c = allData.get(i);
                if (valid(c)) {
                    visibleData.add(c);
                }
            }

            hoverIndex = -1;
            selectedIndex = -1;
            repaint();
        }

        private int indexAt(int mouseX, int mouseY) {
            int w = getWidth() - left - right;
            int h = getHeight() - top - bottom;

            if (visibleData.size() < 2 || w <= 0 || h <= 0
                    || mouseX < left || mouseX > left + w
                    || mouseY < top || mouseY > top + h) {
                return -1;
            }

            double fraction = (mouseX - left) / (double) w;

            return Math.max(0, Math.min(
                    visibleData.size() - 1,
                    (int) Math.round(
                            fraction * (visibleData.size() - 1))));
        }

        @Override
        public String getToolTipText(MouseEvent event) {
            int index = indexAt(event.getX(), event.getY());

            if (index < 0 || index >= visibleData.size()) {
                return null;
            }

            Candle c = visibleData.get(index);

            return "<html><b>Date: " + html(safe(c.date)) + "</b><br>"
                    + "Open: " + html(number(c.open)) + " &nbsp; "
                    + "High: " + html(number(c.high)) + "<br>"
                    + "Low: " + html(number(c.low)) + " &nbsp; "
                    + "Close: " + html(number(c.close)) + "<br>"
                    + "Volume: " + html(String.valueOf(c.volume))
                    + "</html>";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            try {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth() - left - right;
                int h = getHeight() - top - bottom;

                if (visibleData.size() < 2 || w <= 0 || h <= 0) {
                    g2.setColor(MUTED);
                    g2.drawString(
                            "Not enough valid market records to draw the chart.",
                            left, top + 25);
                    return;
                }

                double min = Double.MAX_VALUE;
                double max = -Double.MAX_VALUE;

                for (Candle c : visibleData) {
                    min = Math.min(min, c.close);
                    max = Math.max(max, c.close);
                }

                double span = Math.max(
                        max - min,
                        Math.max(1, Math.abs(max) * 0.002));

                min -= span * 0.06;
                max += span * 0.06;
                span = max - min;

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

                for (int i = 0; i <= 5; i++) {
                    int y = top + i * h / 5;
                    double value = max - i * span / 5.0;

                    g2.setColor(BORDER);
                    g2.drawLine(left, y, left + w, y);

                    g2.setColor(MUTED);
                    g2.drawString(String.format("%.0f", value), 9, y + 4);
                }

                Path2D area = new Path2D.Double();

                for (int i = 0; i < visibleData.size(); i++) {
                    int x = xAt(i, w);
                    int y = yAt(
                            visibleData.get(i).close, min, span, h);

                    if (i == 0) {
                        area.moveTo(x, top + h);
                        area.lineTo(x, y);
                    } else {
                        area.lineTo(x, y);
                    }
                }

                area.lineTo(
                        xAt(visibleData.size() - 1, w), top + h);
                area.closePath();

                g2.setPaint(new GradientPaint(
                        0, top,
                        new Color(52, 211, 210, 45),
                        0, top + h,
                        new Color(52, 211, 210, 2)));

                g2.fill(area);

                g2.setStroke(new BasicStroke(
                        2.8f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));

                for (int i = 1; i < visibleData.size(); i++) {
                    Candle previous = visibleData.get(i - 1);
                    Candle current = visibleData.get(i);

                    int x1 = xAt(i - 1, w);
                    int y1 = yAt(previous.close, min, span, h);

                    int x2 = xAt(i, w);
                    int y2 = yAt(current.close, min, span, h);

                    g2.setColor(
                            current.close >= previous.close ? GREEN : RED);

                    g2.drawLine(x1, y1, x2, y2);
                }

                int last = visibleData.size() - 1;
                int lastX = xAt(last, w);
                int lastY = yAt(
                        visibleData.get(last).close, min, span, h);

                g2.setColor(
                        visibleData.get(last).close
                                >= visibleData.get(last - 1).close
                                ? GREEN : RED);

                g2.fillOval(lastX - 5, lastY - 5, 10, 10);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));

                g2.setColor(GREEN);
                g2.fillOval(left + 4, top + 7, 8, 8);
                g2.drawString("Rise", left + 17, top + 15);

                g2.setColor(RED);
                g2.fillOval(left + 58, top + 7, 8, 8);
                g2.drawString("Fall", left + 71, top + 15);

                int interval = Math.max(
                        1, visibleData.size() / 6);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(MUTED);

                for (int i = 0; i < visibleData.size(); i += interval) {
                    String d = safe(visibleData.get(i).date);

                    if (d.length() > 10) {
                        d = d.substring(0, 10);
                    }

                    g2.drawString(
                            d, xAt(i, w) - 22, top + h + 20);
                }

                if (hoverIndex >= 0
                        && hoverIndex < visibleData.size()) {

                    Candle c = visibleData.get(hoverIndex);

                    int x = xAt(hoverIndex, w);
                    int y = yAt(c.close, min, span, h);

                    g2.setColor(new Color(230, 240, 250, 130));

                    g2.setStroke(new BasicStroke(
                            1f,
                            BasicStroke.CAP_BUTT,
                            BasicStroke.JOIN_MITER,
                            10f,
                            new float[]{4f, 4f},
                            0f));

                    g2.drawLine(x, top, x, top + h);

                    g2.setColor(Color.WHITE);
                    g2.fillOval(x - 5, y - 5, 10, 10);

                    String[] detailLines = {
                            "DATE  " + safe(c.date),
                            "OPEN  " + number(c.open)
                                    + "     HIGH  " + number(c.high),
                            "LOW   " + number(c.low)
                                    + "     CLOSE " + number(c.close),
                            "VOLUME  " + String.valueOf(c.volume)
                    };

                    int cardW = 258;
                    int cardH = 76;
                    int cardX = getWidth() - right - cardW;
                    int cardY = top + 7;

                    g2.setColor(new Color(10, 15, 23, 235));
                    g2.fillRoundRect(
                            cardX, cardY, cardW, cardH, 12, 12);

                    g2.setColor(new Color(75, 104, 133));
                    g2.drawRoundRect(
                            cardX, cardY, cardW, cardH, 12, 12);

                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.setColor(CYAN);
                    g2.drawString(
                            detailLines[0], cardX + 10, cardY + 17);

                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    g2.setColor(TEXT);

                    for (int i = 1; i < detailLines.length; i++) {
                        g2.drawString(
                                detailLines[i],
                                cardX + 10,
                                cardY + 34 + (i - 1) * 13);
                    }
                }

                g2.setColor(MUTED);
                g2.drawString(
                        "Range: " + selectedRange
                                + "  •  Hover for values"
                                + "  •  Click a point for OHLCV",
                        left, getHeight() - 10);

            } finally {
                g2.dispose();
            }
        }

        private int xAt(int index, int width) {
            return left + (int) Math.round(
                    index * width / (double) (visibleData.size() - 1));
        }

        private int yAt(
                double value, double min, double span, int height) {

            return top + (int) Math.round(
                    (min + span - value) / span * height);
        }
    }

    // ============================================================
    // INTERACTIVE MODEL ACCURACY CHART
    // ============================================================

    @SuppressWarnings("serial")
    private static class AccuracyChart extends JPanel {

        private final String[] names = {
                "Random Forest", "SVM", "Logistic Regression"
        };

        private final double[] values;

        private final Color[] colors = {
                CYAN, GREEN, PURPLE
        };

        private int hover = -1;

        AccuracyChart(double rf, double svm, double logistic) {
            values = new double[]{rf, svm, logistic};

            setOpaque(false);
            setPreferredSize(new Dimension(700, 330));
            setToolTipText("");

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int next = barAt(e.getX(), e.getY());

                    if (next != hover) {
                        hover = next;
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hover = -1;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int i = barAt(e.getX(), e.getY());

                    if (i >= 0) {
                        JOptionPane.showMessageDialog(
                                AccuracyChart.this,
                                names[i] + "\nAccuracy: "
                                        + accuracy(values[i])
                                        + "\nThis is the test-set "
                                        + "percentage correctly classified.",
                                "Model details",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            });
        }

        private int barAt(int x, int y) {
            int left = 65;
            int right = 30;
            int top = 30;
            int bottom = 65;

            int cw = Math.max(1, getWidth() - left - right);
            int ch = Math.max(1, getHeight() - top - bottom);
            int group = cw / 3;

            for (int i = 0; i < 3; i++) {
                int cx = left + group * i + group / 2;
                int bw = Math.min(90, group / 2);

                int bh = Double.isFinite(values[i])
                        ? (int) (ch * Math.max(
                                0, Math.min(100, values[i])) / 100.0)
                        : 0;

                int bx = cx - bw / 2;
                int by = top + ch - bh;

                if (x >= bx && x <= bx + bw
                        && y >= by && y <= top + ch) {
                    return i;
                }
            }

            return -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            try {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int left = 65;
                int right = 30;
                int top = 30;
                int bottom = 65;

                int cw = Math.max(100, getWidth() - left - right);
                int ch = Math.max(100, getHeight() - top - bottom);
                int base = top + ch;

                for (int tick = 0; tick <= 100; tick += 20) {
                    int y = base - ch * tick / 100;

                    g2.setColor(BORDER);
                    g2.drawLine(left, y, left + cw, y);

                    g2.setColor(MUTED);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    g2.drawString(tick + "%", 18, y + 4);
                }

                int group = cw / 3;

                for (int i = 0; i < 3; i++) {
                    int cx = left + group * i + group / 2;
                    int bw = Math.min(90, group / 2);

                    if (Double.isFinite(values[i])) {
                        double v = Math.max(
                                0, Math.min(100, values[i]));

                        int bh = (int) (ch * v / 100.0);
                        int x = cx - bw / 2;
                        int y = base - bh;

                        g2.setColor(colors[i]);
                        g2.fillRoundRect(x, y, bw, bh, 14, 14);

                        if (hover == i) {
                            g2.setColor(
                                    new Color(255, 255, 255, 70));
                            g2.fillRoundRect(x, y, bw, bh, 14, 14);
                        }

                        g2.setColor(TEXT);
                        g2.setFont(BOLD);

                        String value =
                                String.format("%.1f%%", values[i]);

                        g2.drawString(
                                value,
                                cx - g2.getFontMetrics()
                                        .stringWidth(value) / 2,
                                Math.max(top + 15, y - 9));

                    } else {
                        g2.setColor(MUTED);
                        g2.drawString("N/A", cx - 10, base - 15);
                    }

                    g2.setColor(MUTED);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));

                    g2.drawString(
                            names[i],
                            cx - g2.getFontMetrics()
                                    .stringWidth(names[i]) / 2,
                            base + 25);
                }

                g2.setColor(MUTED);
                g2.drawString(
                        "Hover over or click a bar for model details.",
                        left, getHeight() - 12);

            } finally {
                g2.dispose();
            }
        }
    }

    // ============================================================
    // COMPONENT HELPERS
    // ============================================================

    private static JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(8, 4, 4, 4));
        return p;
    }

    private static JPanel panel(String title) {
        JPanel p = new JPanel();
        p.setBackground(PANEL);

        p.setBorder(new CompoundBorder(
                new TitledBorder(
                        new LineBorder(BORDER, 1, true),
                        title,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        BOLD,
                        new Color(190, 205, 222)),
                new EmptyBorder(12, 12, 12, 12)));

        return p;
    }

    private static JPanel metricCard(
            String title, String value, Color accent,
            String dialogTitle, String explanation) {

        JButton card = new JButton();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setForeground(TEXT);

        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        card.setFocusPainted(false);
        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Click to learn more");

        JLabel t = label(
                title, MUTED,
                new Font("Segoe UI", Font.BOLD, 10));

        JLabel v = label(
                value, accent,
                new Font("Segoe UI", Font.BOLD, 18));

        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(t);
        card.add(Box.createVerticalStrut(9));
        card.add(v);

        card.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        card,
                        explanation,
                        dialogTitle,
                        JOptionPane.INFORMATION_MESSAGE));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(43, 58, 77));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD);
            }
        });

        return wrapButton(card);
    }

    private static JPanel wrapButton(JButton button) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(button, BorderLayout.CENTER);
        return p;
    }

    private static JButton navButton(String text) {
        JButton b = new JButton(text);

        b.setFont(BOLD);
        b.setForeground(new Color(190, 202, 216));
        b.setBackground(SIDEBAR);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(13, 12, 13, 8));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);

        return b;
    }

    private static JButton smallButton(String text) {
        JButton b = new JButton(text);

        b.setFont(new Font("Segoe UI", Font.BOLD, 10));
        b.setForeground(TEXT);
        b.setBackground(new Color(43, 58, 77));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6, 11, 6, 11));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }

    private static JButton actionButton(String text) {
        JButton b = smallButton(text);
        b.setFont(BOLD);
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        return b;
    }

    private static JLabel label(String text, Color color, Font font) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(font);
        return l;
    }

    private static JPanel vertical(Component first, Component second) {
        JPanel p = new JPanel();

        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(first);
        p.add(Box.createVerticalStrut(6));
        p.add(second);

        return p;
    }

    private static void addInfo(JPanel panel, String text) {
        JLabel l = label("•  " + text, TEXT, NORMAL);
        l.setBorder(new EmptyBorder(7, 8, 7, 8));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(l);
    }

    private static void styleTable(JTable table) {
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(42, 91, 145));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(NORMAL);
        table.setRowHeight(31);
        table.setShowVerticalLines(false);

        table.getTableHeader().setBackground(new Color(39, 54, 73));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    // ============================================================
    // UTILITY METHODS
    // ============================================================

    private static boolean valid(Candle c) {
        return c != null
                && Double.isFinite(c.close)
                && c.close > 0;
    }

    private static double firstClose(List<Candle> data) {
        if (data == null) {
            return Double.NaN;
        }

        for (Candle c : data) {
            if (valid(c)) {
                return c.close;
            }
        }

        return Double.NaN;
    }

    private static double netProfitPerUnit(List<Candle> data) {
        double first = firstClose(data);
        double last = lastClose(data);

        return Double.isFinite(first) && Double.isFinite(last)
                ? last - first : Double.NaN;
    }

    private static double roiPercent(List<Candle> data) {
        double first = firstClose(data);
        double profit = netProfitPerUnit(data);

        return Double.isFinite(first) && first > 0
                && Double.isFinite(profit)
                ? profit / first * 100.0 : Double.NaN;
    }

    private static double profitFactor(List<Candle> data) {
        if (data == null || data.size() < 2) {
            return Double.NaN;
        }

        double grossProfit = 0.0;
        double grossLoss = 0.0;
        double previous = Double.NaN;

        for (Candle c : data) {
            if (!valid(c)) {
                continue;
            }

            if (Double.isFinite(previous)) {
                double change = c.close - previous;

                if (change > 0) {
                    grossProfit += change;
                } else if (change < 0) {
                    grossLoss += -change;
                }
            }

            previous = c.close;
        }

        if (grossProfit == 0.0 && grossLoss == 0.0) {
            return Double.NaN;
        }

        if (grossLoss == 0.0) {
            return grossProfit > 0 ? Double.MAX_VALUE : Double.NaN;
        }

        return grossProfit / grossLoss;
    }

    private static double lastClose(List<Candle> data) {
        for (int i = data.size() - 1; i >= 0; i--) {
            if (valid(data.get(i))) {
                return data.get(i).close;
            }
        }

        return Double.NaN;
    }

    private static String candleDetails(Candle c) {
        return "Date: " + safe(c.date)
                + "\nOpen: " + number(c.open)
                + "\nHigh: " + number(c.high)
                + "\nLow: " + number(c.low)
                + "\nClose: " + number(c.close)
                + "\nVolume: " + String.valueOf(c.volume);
    }

    private static String html(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String safe(String s) {
        return s == null || s.trim().isEmpty()
                ? "N/A" : s;
    }

    private static String number(double n) {
        return Double.isFinite(n)
                ? String.format("%.2f", n) : "N/A";
    }

    private static String money(double n) {
        return Double.isFinite(n)
                ? String.format("%,.2f", n) : "N/A";
    }

    private static String accuracy(double n) {
        return Double.isFinite(n)
                ? String.format("%.2f%%", n) : "N/A";
    }

    private static String probability(double[] p, int index) {
        if (p == null || p.length <= index
                || !Double.isFinite(p[index])) {
            return "N/A";
        }

        return String.format("%.2f%%", p[index] * 100.0);
    }

    private static Color trendColor(String trend) {
        String t = safe(trend).toLowerCase();

        if (t.contains("bull") || t.contains("up")) {
            return GREEN;
        }

        if (t.contains("bear") || t.contains("down")) {
            return RED;
        }

        return CYAN;
    }

    private static void exportCsv(
            Component parent, List<Candle> data) {

        if (data == null || data.isEmpty()) {
            JOptionPane.showMessageDialog(
                    parent,
                    "There is no market data to export.",
                    "Export",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
                new File("nifty50_market_data.csv"));

        if (chooser.showSaveDialog(parent)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (PrintWriter out =
                     new PrintWriter(chooser.getSelectedFile())) {

            out.println("Date,Open,High,Low,Close,Volume");

            for (Candle c : data) {
                if (c == null) {
                    continue;
                }

                out.println(
                        csv(safe(c.date)) + ","
                                + c.open + ","
                                + c.high + ","
                                + c.low + ","
                                + c.close + ","
                                + c.volume);
            }

            JOptionPane.showMessageDialog(
                    parent,
                    "CSV exported successfully.",
                    "Export complete",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not export file:\n" + ex.getMessage(),
                    "Export error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}