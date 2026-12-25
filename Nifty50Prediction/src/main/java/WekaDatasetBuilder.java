import java.util.ArrayList;
import java.util.List;

import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

public class WekaDatasetBuilder {

    public static Instances buildDataset(
            List<Candle> marketData,
            String[] labels) {

        // Define input features
        ArrayList<Attribute> attributes = new ArrayList<>();

        attributes.add(new Attribute("Open"));
        attributes.add(new Attribute("High"));
        attributes.add(new Attribute("Low"));
        attributes.add(new Attribute("Close"));
        attributes.add(new Attribute("Volume"));

        attributes.add(new Attribute("EMA12"));
        attributes.add(new Attribute("EMA26"));
        attributes.add(new Attribute("RSI"));

        attributes.add(new Attribute("MACD"));
        attributes.add(new Attribute("SignalLine"));
        attributes.add(new Attribute("MACDHistogram"));

        // Define target classes
        ArrayList<String> trendValues = new ArrayList<>();

        trendValues.add("Bullish");
        trendValues.add("Bearish");
        trendValues.add("Sideways");

        attributes.add(new Attribute("Trend", trendValues));

        // Create Weka dataset
        Instances dataset = new Instances(
                "Nifty50Trend",
                attributes,
                marketData.size()
        );

        // Set target attribute
        dataset.setClassIndex(attributes.size() - 1);

        // Add data rows
        for (int i = 0; i < marketData.size(); i++) {

            if (i < 14 || i >= labels.length || labels[i] == null) {
                continue;
            }

            Candle c = marketData.get(i);

            // Validate trend label
            int classIndex = trendValues.indexOf(labels[i]);

            if (classIndex == -1) {
                System.out.println(
                    "Invalid trend label at index " + i +
                    ": " + labels[i]
                );
                continue;
            }

            double[] values = new double[attributes.size()];

            values[0] = c.open;
            values[1] = c.high;
            values[2] = c.low;
            values[3] = c.close;
            values[4] = c.volume;

            values[5] = c.ema12;
            values[6] = c.ema26;
            values[7] = c.rsi;

            values[8] = c.macd;
            values[9] = c.signalLine;
            values[10] = c.macdHistogram;

            values[11] = classIndex;

            // Check for missing or invalid numerical values
            boolean valid = true;

            for (int j = 0; j < 11; j++) {
                if (!Double.isFinite(values[j])) {
                    valid = false;
                    break;
                }
            }

            if (valid) {
                dataset.add(new DenseInstance(1.0, values));
            }
        }

        // Display dataset information
        System.out.println("\n========== ML DATASET SUMMARY ==========");

        System.out.println("Total valid instances: "
                + dataset.numInstances());

        System.out.println("Total attributes: "
                + dataset.numAttributes());

        System.out.println("Target attribute: "
                + dataset.classAttribute().name());

        // Display class distribution
        System.out.println("\n========== CLASS DISTRIBUTION ==========");

        int[] counts = dataset.attributeStats(
                dataset.classIndex()
        ).nominalCounts;

        for (int i = 0; i < dataset.numClasses(); i++) {

            System.out.println(
                dataset.classAttribute().value(i) +
                ": " + counts[i]
            );
        }

        System.out.println("========================================");

        return dataset;
    }
}