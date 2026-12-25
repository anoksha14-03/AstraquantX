import java.util.List;

import weka.classifiers.functions.Logistic;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

public class PredictionEngine {

    private static final int FEATURE_COUNT = 11;
    private static final int CLASS_INDEX = 11;
    private static final int TOTAL_ATTRIBUTES = 12;

    public static void predictLatestTrend(
            Instances dataset,
            List<Candle> marketData) throws Exception {

        // ==========================================
        // 1. VALIDATE INPUT DATA
        // ==========================================

        if (dataset == null) {
            throw new IllegalArgumentException(
                    "Dataset cannot be null.");
        }

        if (marketData == null || marketData.isEmpty()) {
            throw new IllegalArgumentException(
                    "Market data is empty.");
        }

        if (dataset.numAttributes() != TOTAL_ATTRIBUTES) {
            throw new IllegalArgumentException(
                    "Dataset must contain 12 attributes: "
                    + "11 features and 1 class attribute.");
        }

        if (dataset.numInstances() < 10) {
            System.out.println(
                    "Not enough data for prediction.");
            return;
        }

        // ==========================================
        // 2. PREPARE TRAINING DATA
        // ==========================================

        Instances trainingData = new Instances(dataset);

        if (trainingData.classIndex() == -1) {
            trainingData.setClassIndex(CLASS_INDEX);
        }

        if (trainingData.classIndex() != CLASS_INDEX) {
            throw new IllegalArgumentException(
                    "Class attribute must be at index 11.");
        }

        if (!trainingData.classAttribute().isNominal()) {
            throw new IllegalArgumentException(
                    "Trend class must be nominal.");
        }

        // Validate feature attributes
        for (int i = 0; i < FEATURE_COUNT; i++) {

            if (!trainingData.attribute(i).isNumeric()) {
                throw new IllegalArgumentException(
                        "Feature at index " + i
                        + " must be numeric.");
            }
        }

        // Remove records without target values
        trainingData.deleteWithMissingClass();

        if (trainingData.numInstances() < 10) {
            System.out.println(
                    "Not enough valid training records.");
            return;
        }

        // ==========================================
        // 3. CHECK TRAINING CLASSES
        // ==========================================

        boolean[] classPresent =
                new boolean[trainingData.numClasses()];

        int differentClasses = 0;

        for (int i = 0;
             i < trainingData.numInstances(); i++) {

            Instance row = trainingData.instance(i);

            int classValue = (int) row.classValue();

            if (classValue >= 0
                    && classValue < classPresent.length
                    && !classPresent[classValue]) {

                classPresent[classValue] = true;
                differentClasses++;
            }
        }

        if (differentClasses < 2) {
            throw new IllegalArgumentException(
                    "Training data must contain at least "
                    + "two different trend classes.");
        }

        // ==========================================
        // 4. GET LATEST MARKET CANDLE
        // ==========================================

        Candle latest =
                marketData.get(marketData.size() - 1);

        if (latest == null) {
            throw new IllegalArgumentException(
                    "Latest candle is null.");
        }

        // ==========================================
        // 5. VALIDATE LATEST CANDLE FEATURES
        // ==========================================

        double[] features = {
            latest.open,
            latest.high,
            latest.low,
            latest.close,
            latest.volume,
            latest.ema12,
            latest.ema26,
            latest.rsi,
            latest.macd,
            latest.signalLine,
            latest.macdHistogram
        };

        for (int i = 0; i < features.length; i++) {

            if (!Double.isFinite(features[i])) {
                throw new IllegalArgumentException(
                        "Invalid market feature at index " + i);
            }
        }

        // ==========================================
        // 6. TRAIN LOGISTIC REGRESSION
        // ==========================================

        Logistic model = new Logistic();

        model.buildClassifier(trainingData);

        // ==========================================
        // 7. CREATE LATEST PREDICTION INSTANCE
        // ==========================================

        Instance newData =
                new DenseInstance(TOTAL_ATTRIBUTES);

        newData.setDataset(trainingData);

        for (int i = 0; i < FEATURE_COUNT; i++) {
            newData.setValue(i, features[i]);
        }

        // Unknown target class
        newData.setMissing(CLASS_INDEX);

        // ==========================================
        // 8. PREDICT MARKET TREND
        // ==========================================

        double prediction =
                model.classifyInstance(newData);

        if (!Double.isFinite(prediction)
                || prediction < 0
                || prediction >= trainingData.numClasses()) {

            System.out.println(
                    "Unable to predict the latest trend.");
            return;
        }

        String predictedTrend =
                trainingData.classAttribute().value(
                        (int) prediction);

        // ==========================================
        // 9. GET PREDICTION PROBABILITIES
        // ==========================================

        double[] probabilities =
                model.distributionForInstance(newData);

        if (probabilities == null
                || probabilities.length != trainingData.numClasses()) {

            throw new IllegalStateException(
                    "Invalid prediction probabilities.");
        }

        // ==========================================
        // 10. GENERATE SIGNAL
        // ==========================================

        String signal;

        if (predictedTrend.equalsIgnoreCase("Bullish")) {

            signal = "BUY";

        } else if (predictedTrend.equalsIgnoreCase("Bearish")) {

            signal = "SELL";

        } else {

            signal = "HOLD";
        }

        // ==========================================
        // 11. DISPLAY PREDICTION RESULTS
        // ==========================================

        System.out.println();
        System.out.println("======================================");
        System.out.println("      NIFTY 50 TREND PREDICTION");
        System.out.println("======================================");

        System.out.println(
                "Latest Data Date: " + latest.date);

        System.out.println(
                "Predicted Trend: " + predictedTrend);

        System.out.println(
                "Suggested Signal: " + signal);

        System.out.println();
        System.out.println("Prediction Probabilities:");

        for (int i = 0; i < probabilities.length; i++) {

            String trend =
                    trainingData.classAttribute().value(i);

            System.out.printf(
                    "%s: %.2f%%%n",
                    trend,
                    probabilities[i] * 100);
        }

        System.out.println();
        System.out.println(
                "Model Used: Logistic Regression");

        System.out.println("======================================");

        // ==========================================
        // 12. OPEN NIFTY 50 DASHBOARD
        // ==========================================

        NiftyDashboard.showDashboard(
                latest.date,
                predictedTrend,
                signal,
                probabilities,
                latest.ema12,
                latest.ema26,
                latest.rsi,
                latest.macd,
                latest.signalLine,
                latest.macdHistogram,
                ModelTrainer.randomForestAccuracy,
                ModelTrainer.svmAccuracy,
                ModelTrainer.logisticAccuracy,
                marketData
        );
    }
}