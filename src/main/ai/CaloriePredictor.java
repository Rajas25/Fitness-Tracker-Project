// ai/CaloriePredictor.java
package ai;

import java.util.*;

public class CaloriePredictor {
    private SimpleNeuralNetwork neuralNetwork;
    private Random random;
    
    public CaloriePredictor() {
        // Input: [weight, height, age, activity_level, duration]
        // Output: predicted calories
        this.neuralNetwork = new SimpleNeuralNetwork(5, 10, 1);
        this.random = new Random();
        trainModel();
    }
    
    private void trainModel() {
        // Generate synthetic training data
        double[][] inputs = new double[200][5];
        double[][] targets = new double[200][1];
        
        for (int i = 0; i < 200; i++) {
            // Generate realistic user data
            inputs[i][0] = (50 + random.nextInt(50)) / 100.0; // weight 50-100kg
            inputs[i][1] = (150 + random.nextInt(40)) / 200.0; // height 150-190cm
            inputs[i][2] = (18 + random.nextInt(47)) / 65.0; // age 18-65
            inputs[i][3] = random.nextDouble(); // activity level
            inputs[i][4] = (15 + random.nextInt(105)) / 120.0; // duration 15-120 mins
            
            // Calculate BMR-based calorie estimate (Harris-Benedict equation simplified)
            double weight = inputs[i][0] * 100;
            double height = inputs[i][1] * 200;
            double age = inputs[i][2] * 65;
            double activity = inputs[i][3];
            double duration = inputs[i][4] * 120;
            
            // BMR calculation (simplified)
            double bmr = (10 * weight) + (6.25 * height) - (5 * age) + 5;
            
            // Activity multiplier
            double activityMultiplier = 1.2 + (activity * 0.8);
            
            // Calories burned during exercise
            double exerciseCalories = (duration / 60.0) * 8 * weight * activityMultiplier;
            
            targets[i][0] = (exerciseCalories / 1000.0); // Normalize
        }
        
        neuralNetwork.train(inputs, targets, 1500, 0.01);
    }
    
    public int predictCalories(double weight, double height, int age, 
                               double activityLevel, int durationMinutes) {
        double[] input = {
            weight / 100.0,
            height / 200.0,
            age / 65.0,
            activityLevel,
            durationMinutes / 120.0
        };
        
        double[] prediction = neuralNetwork.predict(input);
        
        // Denormalize and return
        return (int) (prediction[0] * 1000);
    }
    
    public Map<String, Integer> predictMealCalories(String mealDescription) {
        Map<String, Integer> nutrition = new HashMap<>();
        
        // AI-based meal analysis (simplified simulation)
        String lowerDesc = mealDescription.toLowerCase();
        
        int baseCalories = 0;
        int protein = 0;
        int carbs = 0;
        int fat = 0;
        
        // Protein sources
        if (lowerDesc.contains("chicken")) {
            baseCalories += 200;
            protein += 30;
            fat += 5;
        } else if (lowerDesc.contains("beef") || lowerDesc.contains("steak")) {
            baseCalories += 300;
            protein += 25;
            fat += 20;
        } else if (lowerDesc.contains("fish") || lowerDesc.contains("salmon")) {
            baseCalories += 250;
            protein += 22;
            fat += 15;
        } else if (lowerDesc.contains("egg")) {
            baseCalories += 150;
            protein += 12;
            fat += 10;
        } else if (lowerDesc.contains("tofu") || lowerDesc.contains("beans")) {
            baseCalories += 180;
            protein += 15;
            carbs += 10;
            fat += 8;
        }
        
        // Carb sources
        if (lowerDesc.contains("rice")) {
            baseCalories += 200;
            carbs += 45;
        } else if (lowerDesc.contains("pasta") || lowerDesc.contains("noodle")) {
            baseCalories += 220;
            carbs += 43;
        } else if (lowerDesc.contains("bread") || lowerDesc.contains("toast")) {
            baseCalories += 150;
            carbs += 30;
        } else if (lowerDesc.contains("potato")) {
            baseCalories += 160;
            carbs += 37;
        } else if (lowerDesc.contains("quinoa")) {
            baseCalories += 180;
            carbs += 35;
            protein += 8;
        }
        
        // Vegetables (low calorie, high nutrients)
        if (lowerDesc.contains("vegetable") || lowerDesc.contains("salad")) {
            baseCalories += 50;
            carbs += 10;
        }
        
        // Sauces and extras
        if (lowerDesc.contains("cheese")) {
            baseCalories += 100;
            fat += 9;
        } else if (lowerDesc.contains("oil") || lowerDesc.contains("olive")) {
            baseCalories += 120;
            fat += 14;
        } else if (lowerDesc.contains("sauce")) {
            baseCalories += 50;
            carbs += 5;
        }
        
        // Portion size adjustment
        if (lowerDesc.contains("large") || lowerDesc.contains("big")) {
            baseCalories = (int)(baseCalories * 1.5);
            protein = (int)(protein * 1.5);
            carbs = (int)(carbs * 1.5);
            fat = (int)(fat * 1.5);
        } else if (lowerDesc.contains("small")) {
            baseCalories = (int)(baseCalories * 0.6);
            protein = (int)(protein * 0.6);
            carbs = (int)(carbs * 0.6);
            fat = (int)(fat * 0.6);
        }
        
        nutrition.put("calories", baseCalories);
        nutrition.put("protein", protein);
        nutrition.put("carbs", carbs);
        nutrition.put("fat", fat);
        
        return nutrition;
    }
    
    public String getNutritionAdvice(int calories, int protein, int carbs, int fat) {
        StringBuilder advice = new StringBuilder();
        
        // Calculate percentages
        double proteinCal = protein * 4;
        double carbsCal = carbs * 4;
        double fatCal = fat * 9;
        double totalCal = calories;
        
        double proteinPercent = (proteinCal / totalCal) * 100;
        double carbsPercent = (carbsCal / totalCal) * 100;
        double fatPercent = (fatCal / totalCal) * 100;
        
        advice.append("Nutrition Analysis:\n");
        advice.append(String.format("Protein: %.1f%% ", proteinPercent));
        if (proteinPercent < 15) {
            advice.append("(Consider adding more protein)\n");
        } else if (proteinPercent > 35) {
            advice.append("(Excellent protein intake)\n");
        } else {
            advice.append("(Good balance)\n");
        }
        
        advice.append(String.format("Carbs: %.1f%% ", carbsPercent));
        if (carbsPercent < 45) {
            advice.append("(Low carb - good for weight loss)\n");
        } else if (carbsPercent > 65) {
            advice.append("(High carb - good for energy)\n");
        } else {
            advice.append("(Balanced)\n");
        }
        
        advice.append(String.format("Fat: %.1f%% ", fatPercent));
        if (fatPercent > 35) {
            advice.append("(Consider reducing fat intake)\n");
        } else if (fatPercent < 20) {
            advice.append("(Low fat - add healthy fats)\n");
        } else {
            advice.append("(Healthy range)\n");
        }
        
        return advice.toString();
    }
}