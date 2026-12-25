import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import weka.core.Instances;

public class NiftyPredictor {

    public static void main(String[] args) throws Exception {

        String line;
        String csvSplitBy = ",";

        List<Candle> marketData = new ArrayList<>();

        // Step 1: Load CSV from Maven resources
        InputStream input = NiftyPredictor.class
                .getClassLoader()
                .getResourceAsStream("data/Nifty50.csv");

        if (input == null) {

            System.out.println("CSV file not found!");
            System.out.println(
                    "Check src/main/resources/data/Nifty50.csv"
            );

            return;
        }

        try (
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(input)
                )
        ) {

            // Skip header
            String header = br.readLine();

            if (header == null) {
                System.out.println("CSV file is empty!");
                return;
            }

            // Read CSV rows
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(csvSplitBy, -1);

                if (data.length < 6) {
                    System.out.println("Invalid row: " + line);
                    continue;
                }

                try {

                    String date = data[0].trim();

                    double open =
                            Double.parseDouble(data[1].trim());

                    double high =
                            Double.parseDouble(data[2].trim());

                    double low =
                            Double.parseDouble(data[3].trim());

                    double close =
                            Double.parseDouble(data[4].trim());

                    long volume =
                            Long.parseLong(data[5].trim());

                    Candle candle = new Candle(
                            date, open, high, low, close, volume
                    );

                    marketData.add(candle);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid numeric data: " + line
                    );
                }
            }

            System.out.println(
                    "Step 1 Complete! Successfully loaded "
                    + marketData.size()
                    + " rows of market data."
            );

        } catch (IOException e) {

            System.out.println("Error reading CSV file!");
            e.printStackTrace();
            return;
        }

        if (marketData.isEmpty()) {
            System.out.println("No valid market data available!");
            return;
        }

        // Arrange data from oldest date to newest date
        Collections.reverse(marketData);

        // Step 2: Calculate EMA12 and EMA26
        double[] ema12 =
                TechnicalIndicators.calculateEMA(marketData, 12);

        double[] ema26 =
                TechnicalIndicators.calculateEMA(marketData, 26);

        for (int i = 0; i < marketData.size(); i++) {

            marketData.get(i).ema12 = ema12[i];
            marketData.get(i).ema26 = ema26[i];
        }

        // Display EMA values
        System.out.println("\nEMA Calculation:");
        System.out.println("Date\t\tClose\t\tEMA12\t\tEMA26");

        for (Candle c : marketData) {

            System.out.println(
                    c.date + "\t" +
                    c.close + "\t" +
                    c.ema12 + "\t" +
                    c.ema26
            );
        }

        // Step 3: Calculate RSI
        double[] rsi =
                TechnicalIndicators.calculateRSI(marketData, 14);

        for (int i = 0; i < marketData.size(); i++) {
            marketData.get(i).rsi = rsi[i];
        }

        // Display RSI values
        System.out.println("\nRSI Calculation:");
        System.out.println("Date\t\tClose\t\tRSI");

        for (Candle c : marketData) {

            System.out.println(
                    c.date + "\t" +
                    c.close + "\t" +
                    c.rsi
            );
        }

        // Step 4: Calculate MACD
        TechnicalIndicators.calculateMACD(marketData);

        // Display MACD values
        System.out.println("\nMACD Calculation:");

        System.out.println(
                "Date\t\tMACD\t\tSignal Line\tHistogram"
        );

        for (Candle c : marketData) {

            System.out.println(
                    c.date + "\t" +
                    c.macd + "\t" +
                    c.signalLine + "\t" +
                    c.macdHistogram
            );
        }

        // Step 5: Create trend labels
        String[] labels =
                TrendLabeler.createLabels(marketData);

        // Step 6: Build ML dataset
        Instances dataset =
                WekaDatasetBuilder.buildDataset(
                        marketData, labels
                );

        System.out.println(
                "\nML Dataset Created Successfully!"
        );

        System.out.println(
                "Total dataset rows: " + dataset.numInstances()
        );

        System.out.println(
                "Total attributes: " + dataset.numAttributes()
        );

        System.out.println(
                "Target attribute: "
                + dataset.classAttribute().name()
        );

        // Display class distribution
        System.out.println("\nClass Distribution:");

        int[] classCounts =
                dataset.attributeStats(
                        dataset.classIndex()
                ).nominalCounts;

        for (int i = 0; i < dataset.numClasses(); i++) {

            System.out.println(
                    dataset.classAttribute().value(i)
                    + ": " + classCounts[i]
            );
        }

        // Check whether sufficient data is available
        if (dataset.numInstances() < 10) {

            System.out.println(
                    "\nNot enough data for ML model training."
            );

            return;
        }

        // Step 7: Train ML models using 90:10 split
        System.out.println(
                "\nStarting ML Model Training (90:10)..."
        );

        ModelTrainer.trainModels(dataset);

        // Step 8: Predict latest trend and open dashboard
        System.out.println(
                "\nGenerating latest trend prediction..."
        );

        PredictionEngine.predictLatestTrend(
                dataset, marketData
        );
    }
}