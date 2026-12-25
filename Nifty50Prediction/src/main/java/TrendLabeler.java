import java.util.List;

public class TrendLabeler {

    public static String[] createLabels(List<Candle> marketData) {

        int size = marketData.size();
        String[] labels = new String[size];

        for (int i = 0; i < size - 1; i++) {

            double todayClose = marketData.get(i).close;
            double nextClose = marketData.get(i + 1).close;

            double change =
                ((nextClose - todayClose) / todayClose) * 100;

            if (change > 0.2) {
                labels[i] = "Bullish";
            }
            else if (change < -0.2) {
                labels[i] = "Bearish";
            }
            else {
                labels[i] = "Sideways";
            }
        }

        // Last row has no next-day closing price
        labels[size - 1] = null;

        return labels;
    }
}
