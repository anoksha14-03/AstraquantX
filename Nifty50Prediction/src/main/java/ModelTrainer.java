import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import weka.classifiers.functions.SMO;
import weka.classifiers.functions.Logistic;
import weka.classifiers.functions.supportVector.PolyKernel;
import weka.core.Instances;
import weka.filters.Filter;
import weka.filters.supervised.instance.Resample;

import java.util.Random;

public class ModelTrainer {

    public static double randomForestAccuracy;
    public static double svmAccuracy;
    public static double logisticAccuracy;

    public static void trainModels(Instances dataset) throws Exception {

        if (dataset.numInstances() < 10) {
            System.out.println("Not enough data to train.");
            return;
        }

        if (dataset.classIndex() < 0) {
            dataset.setClassIndex(dataset.numAttributes() - 1);
        }

        System.out.println("\nCLASS DISTRIBUTION:");

        for (int i = 0; i < dataset.numClasses(); i++) {
            int count = 0;

            for (int j = 0; j < dataset.numInstances(); j++) {
                if (!dataset.instance(j).classIsMissing()
                        && (int) dataset.instance(j).classValue() == i) {
                    count++;
                }
            }

            System.out.println(
                dataset.classAttribute().value(i) + ": " + count
            );
        }

        // Stratified train-test split
        Instances shuffledData = new Instances(dataset);
        shuffledData.randomize(new Random(1));
        shuffledData.stratify(5);

        Instances trainData = shuffledData.trainCV(5, 0);
        Instances testData = shuffledData.testCV(5, 0);

        // RANDOM FOREST
        Classifier randomForest = new RandomForest();

        randomForestAccuracy = evaluateModel(
            "Random Forest", randomForest, trainData, testData
        );

        // SVM
        SMO svm = new SMO();
        svm.setKernel(new PolyKernel());
        svm.setC(1.0);

        // Balance SVM training data only
        Resample resample = new Resample();
        resample.setBiasToUniformClass(1.0);
        resample.setSampleSizePercent(100.0);
        resample.setNoReplacement(false);
        resample.setRandomSeed(1);

        resample.setInputFormat(trainData);

        Instances balancedSvmTrain =
            Filter.useFilter(trainData, resample);

        balancedSvmTrain.setClassIndex(trainData.classIndex());

        svmAccuracy = evaluateModel(
            "SVM", svm, balancedSvmTrain, testData
        );

        // LOGISTIC REGRESSION
        Classifier logistic = new Logistic();

        logisticAccuracy = evaluateModel(
            "Logistic Regression", logistic, trainData, testData
        );
    }

    public static double evaluateModel(
            String name,
            Classifier model,
            Instances trainData,
            Instances testData) throws Exception {

        model.buildClassifier(trainData);

        Evaluation evaluation = new Evaluation(trainData);
        evaluation.evaluateModel(model, testData);

        System.out.println("\n==============================");
        System.out.println(name);
        System.out.println("==============================");

        double accuracy = evaluation.pctCorrect();

        double[][] matrix = evaluation.confusionMatrix();

        double weightedPrecision = 0.0;
        double weightedRecall = 0.0;
        double weightedF1 = 0.0;
        double total = 0.0;

        for (int i = 0; i < testData.numClasses(); i++) {

            double tp = matrix[i][i];
            double actual = 0.0;
            double predicted = 0.0;

            for (int j = 0; j < testData.numClasses(); j++) {
                actual += matrix[i][j];
                predicted += matrix[j][i];
            }

            double p = predicted == 0 ? 0.0 : tp / predicted;
            double r = actual == 0 ? 0.0 : tp / actual;

            double classF1 = (p + r) == 0
                    ? 0.0
                    : 2.0 * p * r / (p + r);

            weightedPrecision += p * actual;
            weightedRecall += r * actual;
            weightedF1 += classF1 * actual;
            total += actual;
        }

        double precision = total == 0 ? 0.0 :
                weightedPrecision / total;

        double recall = total == 0 ? 0.0 :
                weightedRecall / total;

        double f1 = total == 0 ? 0.0 :
                weightedF1 / total;

        System.out.println("Accuracy: " + accuracy + "%");
        System.out.println("Precision: " + precision);
        System.out.println("Recall: " + recall);
        System.out.println("F1 Score: " + f1);

        System.out.println("\nConfusion Matrix:");
        System.out.println(evaluation.toMatrixString());

        System.out.println("\nCLASS-WISE RESULTS:");

        for (int i = 0; i < testData.numClasses(); i++) {

            double tp = matrix[i][i];
            double actual = 0.0;
            double predicted = 0.0;

            for (int j = 0; j < testData.numClasses(); j++) {
                actual += matrix[i][j];
                predicted += matrix[j][i];
            }

            double classPrecision =
                predicted == 0 ? 0.0 : tp / predicted;

            double classRecall =
                actual == 0 ? 0.0 : tp / actual;

            double classF1 =
                (classPrecision + classRecall) == 0
                ? 0.0
                : 2.0 * classPrecision * classRecall
                    / (classPrecision + classRecall);

            System.out.println(
                "\n" + testData.classAttribute().value(i)
            );

            System.out.println("Actual: " + actual);
            System.out.println("Predicted: " + predicted);
            System.out.println("Precision: " + classPrecision);
            System.out.println("Recall: " + classRecall);
            System.out.println("F1 Score: " + classF1);
        }

        return accuracy;
    }
}