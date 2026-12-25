import java.util.List;

public class TechnicalIndicators {

    // Calculate EMA
    public static double[] calculateEMA(List<Candle> marketData, int period) {

        double[] ema = new double[marketData.size()];

        if (marketData.isEmpty()) {
            return ema;
        }

        double k = 2.0 / (period + 1);

        ema[0] = marketData.get(0).close;

        for (int i = 1; i < marketData.size(); i++) {

            double currentClose = marketData.get(i).close;

            ema[i] = (currentClose * k)
                   + (ema[i - 1] * (1 - k));
        }

        return ema;
    }

    // Calculate RSI
    public static double[] calculateRSI(List<Candle> marketData, int period) {

        double[] rsi = new double[marketData.size()];

        if (marketData.size() <= period) {
            return rsi;
        }

        double totalGain = 0;
        double totalLoss = 0;

        for (int i = 1; i <= period; i++) {

            double change = marketData.get(i).close
                          - marketData.get(i - 1).close;

            if (change > 0) {
                totalGain += change;
            } else {
                totalLoss += Math.abs(change);
            }
        }

        double avgGain = totalGain / period;
        double avgLoss = totalLoss / period;

        if (avgLoss == 0) {
            rsi[period] = (avgGain == 0) ? 50 : 100;
        } else {
            double rs = avgGain / avgLoss;
            rsi[period] = 100 - (100 / (1 + rs));
        }

        for (int i = period + 1; i < marketData.size(); i++) {

            double change = marketData.get(i).close
                          - marketData.get(i - 1).close;

            double gain = Math.max(change, 0);
            double loss = Math.max(-change, 0);

            avgGain = ((avgGain * (period - 1)) + gain) / period;
            avgLoss = ((avgLoss * (period - 1)) + loss) / period;

            if (avgLoss == 0) {
                rsi[i] = (avgGain == 0) ? 50 : 100;
            } else {
                double rs = avgGain / avgLoss;
                rsi[i] = 100 - (100 / (1 + rs));
            }
        }

        return rsi;
    }

    // Calculate MACD
    public static void calculateMACD(List<Candle> marketData) {

        int size = marketData.size();

        if (size == 0) {
            return;
        }

        double[] ema12 = calculateEMA(marketData, 12);
        double[] ema26 = calculateEMA(marketData, 26);

        double[] macd = new double[size];

        for (int i = 0; i < size; i++) {

            macd[i] = ema12[i] - ema26[i];
            marketData.get(i).macd = macd[i];
        }

        double multiplier = 2.0 / (9 + 1);

        double signal = macd[0];

        for (int i = 0; i < size; i++) {

            if (i > 0) {
                signal = (macd[i] * multiplier)
                       + (signal * (1 - multiplier));
            }

            marketData.get(i).signalLine = signal;

            marketData.get(i).macdHistogram =
                    macd[i] - signal;
        }
    }
}