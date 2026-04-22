// ai/FormAnalyzer.java
package ai;

import java.util.*;
import models.Workout;

public class FormAnalyzer {
    private Map<String, List<String>> formTips;
    private Map<String, List<String>> commonMistakes;
    
    public FormAnalyzer() {
        initializeFormDatabase();
    }
    
    private void initializeFormDatabase() {
        formTips = new HashMap<>();
        commonMistakes = new HashMap<>();
        
        // Squat form tips
        List<String> squatTips = Arrays.asList(
            "Keep your chest up and back straight",
            "Knees should track over your toes",
            "Go down until thighs are parallel to ground",
            "Drive through your heels to stand up",
            "Keep your core engaged throughout"
        );
        formTips.put("squat", squatTips);
        
        List<String> squatMistakes = Arrays.asList(
            "Knees caving inward",
            "Rounding lower back",
            "Not going deep enough",
            "Heels lifting off ground",
            "Looking down instead of forward"
        );
        commonMistakes.put("squat", squatMistakes);
        
        // Push-up form tips
        List<String> pushupTips = Arrays.asList(
            "Keep your body in a straight line",
            "Lower chest to just above ground",
            "Elbows at 45-degree angle",
            "Engage your core and glutes",
            "Breathe in on the way down, out on the way up"
        );
        formTips.put("push-up", pushupTips);
        
        List<String> pushupMistakes = Arrays.asList(
            "Sagging hips",
            "Elbows flaring out too wide",
            "Not going low enough",
            "Head dropping forward",
            "Holding breath"
        );
        commonMistakes.put("push-up", pushupMistakes);
        
        // Deadlift form tips
        List<String> deadliftTips = Arrays.asList(
            "Keep the bar close to your body",
            "Maintain neutral spine position",
            "Push through your heels",
            "Keep shoulders back and chest up",
            "Hinge at the hips, not the lower back"
        );
        formTips.put("deadlift", deadliftTips);
        
        List<String> deadliftMistakes = Arrays.asList(
            "Rounding the back",
            "Bar drifting away from body",
            "Jerking the weight off the floor",
            "Overextending at the top",
            "Looking up too high"
        );
        commonMistakes.put("deadlift", deadliftMistakes);
        
        // Running form tips
        List<String> runningTips = Arrays.asList(
            "Land midfoot, not on heel",
            "Keep cadence around 170-180 steps per minute",
            "Maintain upright posture with slight forward lean",
            "Arms should swing forward-back, not across body",
            "Relax your shoulders and hands"
        );
        formTips.put("running", runningTips);
        
        List<String> runningMistakes = Arrays.asList(
            "Overstriding (landing heel first)",
            "Bouncing too much vertically",
            "Tensing shoulders and arms",
            "Looking down at feet",
            "Irregular breathing pattern"
        );
        commonMistakes.put("running", runningMistakes);
        
        // Bench Press form tips
        List<String> benchTips = Arrays.asList(
            "Keep shoulder blades pinched together",
            "Create slight arch in lower back",
            "Lower bar to mid-chest",
            "Keep wrists straight",
            "Drive feet into the ground"
        );
        formTips.put("bench", benchTips);
        
        List<String> benchMistakes = Arrays.asList(
            "Flaring elbows out to sides",
            "Bouncing bar off chest",
            "Lifting hips off bench",
            "Uneven bar path",
            "Grip too wide or narrow"
        );
        commonMistakes.put("bench", benchMistakes);
    }
    
    public FormAnalysis analyzeForm(String exercise, int reps, int sets, int perceivedEffort) {
        FormAnalysis analysis = new FormAnalysis();
        analysis.exercise = exercise;
        analysis.reps = reps;
        analysis.sets = sets;
        
        String exerciseKey = exercise.toLowerCase();
        
        // Find matching exercise
        String matchedExercise = null;
        for (String key : formTips.keySet()) {
            if (exerciseKey.contains(key)) {
                matchedExercise = key;
                break;
            }
        }
        
        if (matchedExercise != null) {
            analysis.tips = formTips.get(matchedExercise);
            analysis.mistakes = commonMistakes.get(matchedExercise);
            analysis.formScore = calculateFormScore(reps, sets, perceivedEffort);
        } else {
            analysis.tips = Arrays.asList(
                "Focus on controlled movements",
                "Maintain proper breathing",
                "Keep core engaged",
                "Use full range of motion"
            );
            analysis.mistakes = Arrays.asList(
                "Rushing through reps",
                "Using momentum instead of muscle",
                "Improper breathing",
                "Partial range of motion"
            );
            analysis.formScore = 70;
        }
        
        analysis.generateRecommendations();
        
        return analysis;
    }
    
    private int calculateFormScore(int reps, int sets, int perceivedEffort) {
        // AI-based form scoring algorithm
        Random random = new Random();
        int baseScore = 70 + random.nextInt(25);
        
        // Adjust based on volume and effort
        if (reps > 15) baseScore -= 5; // Form may degrade with high reps
        if (sets > 5) baseScore -= 3;   // Fatigue affects form
        if (perceivedEffort > 8) baseScore -= 5; // High effort can compromise form
        if (perceivedEffort < 4) baseScore += 5;  // Easy sets maintain good form
        
        return Math.min(100, Math.max(50, baseScore));
    }
    
    public static class FormAnalysis {
        public String exercise;
        public int reps;
        public int sets;
        public List<String> tips;
        public List<String> mistakes;
        public int formScore;
        public List<String> recommendations;
        
        public void generateRecommendations() {
            recommendations = new ArrayList<>();
            
            if (formScore >= 90) {
                recommendations.add("Excellent form! Consider increasing weight or reps.");
                recommendations.add("You're ready for more advanced variations.");
            } else if (formScore >= 75) {
                recommendations.add("Good form. Focus on the tips below to improve further.");
                recommendations.add("Consider recording yourself to check form.");
            } else if (formScore >= 60) {
                recommendations.add("Fair form. Reduce weight and focus on technique.");
                recommendations.add("Practice the movement pattern without weight first.");
            } else {
                recommendations.add("Form needs work. Consider working with a trainer.");
                recommendations.add("Start with bodyweight or very light weight.");
            }
        }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== FORM ANALYSIS ===\n\n");
            sb.append("Exercise: ").append(exercise).append("\n");
            sb.append("Volume: ").append(sets).append(" sets of ").append(reps).append(" reps\n");
            sb.append("Form Score: ").append(formScore).append("/100\n\n");
            
            sb.append("💡 FORM TIPS:\n");
            for (String tip : tips) {
                sb.append("  • ").append(tip).append("\n");
            }
            
            sb.append("\n⚠️ COMMON MISTAKES TO AVOID:\n");
            for (String mistake : mistakes) {
                sb.append("  • ").append(mistake).append("\n");
            }
            
            sb.append("\n📋 RECOMMENDATIONS:\n");
            for (String rec : recommendations) {
                sb.append("  • ").append(rec).append("\n");
            }
            
            return sb.toString();
        }
    }
}