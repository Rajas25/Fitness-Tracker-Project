// ai/SimpleNeuralNetwork.java
package ai;

import java.util.*;

public class SimpleNeuralNetwork {
    private double[][] weights1;
    private double[][] weights2;
    private double[] bias1;
    private double[] bias2;
    private int inputSize;
    private int hiddenSize;
    private int outputSize;
    private Random random;
    
    public SimpleNeuralNetwork(int inputSize, int hiddenSize, int outputSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;
        this.random = new Random();
        
        weights1 = new double[inputSize][hiddenSize];
        weights2 = new double[hiddenSize][outputSize];
        bias1 = new double[hiddenSize];
        bias2 = new double[outputSize];
        
        initializeWeights();
    }
    
    private void initializeWeights() {
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < hiddenSize; j++) {
                weights1[i][j] = random.nextGaussian() * 0.1;
            }
        }
        
        for (int i = 0; i < hiddenSize; i++) {
            for (int j = 0; j < outputSize; j++) {
                weights2[i][j] = random.nextGaussian() * 0.1;
            }
            bias1[i] = random.nextGaussian() * 0.1;
        }
        
        for (int i = 0; i < outputSize; i++) {
            bias2[i] = random.nextGaussian() * 0.1;
        }
    }
    
    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }
    
    private double sigmoidDerivative(double x) {
        return x * (1 - x);
    }
    
    public double[] predict(double[] input) {
        double[] hidden = new double[hiddenSize];
        double[] output = new double[outputSize];
        
        // Input to hidden layer
        for (int j = 0; j < hiddenSize; j++) {
            double sum = bias1[j];
            for (int i = 0; i < inputSize; i++) {
                sum += input[i] * weights1[i][j];
            }
            hidden[j] = sigmoid(sum);
        }
        
        // Hidden to output layer
        for (int j = 0; j < outputSize; j++) {
            double sum = bias2[j];
            for (int i = 0; i < hiddenSize; i++) {
                sum += hidden[i] * weights2[i][j];
            }
            output[j] = sigmoid(sum);
        }
        
        return output;
    }
    
    public void train(double[][] inputs, double[][] targets, int epochs, double learningRate) {
        for (int epoch = 0; epoch < epochs; epoch++) {
            for (int sample = 0; sample < inputs.length; sample++) {
                // Forward propagation
                double[] hidden = new double[hiddenSize];
                double[] output = new double[outputSize];
                
                for (int j = 0; j < hiddenSize; j++) {
                    double sum = bias1[j];
                    for (int i = 0; i < inputSize; i++) {
                        sum += inputs[sample][i] * weights1[i][j];
                    }
                    hidden[j] = sigmoid(sum);
                }
                
                for (int j = 0; j < outputSize; j++) {
                    double sum = bias2[j];
                    for (int i = 0; i < hiddenSize; i++) {
                        sum += hidden[i] * weights2[i][j];
                    }
                    output[j] = sigmoid(sum);
                }
                
                // Backpropagation
                double[] outputErrors = new double[outputSize];
                for (int j = 0; j < outputSize; j++) {
                    outputErrors[j] = (targets[sample][j] - output[j]) * sigmoidDerivative(output[j]);
                }
                
                double[] hiddenErrors = new double[hiddenSize];
                for (int j = 0; j < hiddenSize; j++) {
                    double error = 0;
                    for (int k = 0; k < outputSize; k++) {
                        error += outputErrors[k] * weights2[j][k];
                    }
                    hiddenErrors[j] = error * sigmoidDerivative(hidden[j]);
                }
                
                // Update weights and biases
                for (int j = 0; j < hiddenSize; j++) {
                    for (int k = 0; k < outputSize; k++) {
                        weights2[j][k] += learningRate * outputErrors[k] * hidden[j];
                    }
                }
                
                for (int i = 0; i < inputSize; i++) {
                    for (int j = 0; j < hiddenSize; j++) {
                        weights1[i][j] += learningRate * hiddenErrors[j] * inputs[sample][i];
                    }
                }
                
                for (int j = 0; j < outputSize; j++) {
                    bias2[j] += learningRate * outputErrors[j];
                }
                
                for (int j = 0; j < hiddenSize; j++) {
                    bias1[j] += learningRate * hiddenErrors[j];
                }
            }
        }
    }
}