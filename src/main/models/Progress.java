// models/Progress.java
package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

public class Progress implements Serializable {
    private List<ProgressEntry> entries;
    
    public Progress() {
        this.entries = new ArrayList<>();
    }
    
    public void addEntry(ProgressEntry entry) {
        entries.add(entry);
    }
    
    public List<ProgressEntry> getEntries() {
        return entries;
    }
    
    public List<ProgressEntry> getEntriesBetween(LocalDate start, LocalDate end) {
        List<ProgressEntry> filtered = new ArrayList<>();
        for (ProgressEntry entry : entries) {
            if (!entry.getDate().isBefore(start) && !entry.getDate().isAfter(end)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
    
    public double getWeightChange() {
        if (entries.size() < 2) return 0;
        ProgressEntry first = entries.get(0);
        ProgressEntry last = entries.get(entries.size() - 1);
        return last.getWeight() - first.getWeight();
    }
    
    public Map<String, Double> getAverageMetrics() {
        Map<String, Double> averages = new HashMap<>();
        if (entries.isEmpty()) {
            averages.put("weight", 0.0);
            averages.put("bodyFat", 0.0);
            averages.put("muscle", 0.0);
            return averages;
        }
        
        double totalWeight = 0, totalBodyFat = 0, totalMuscle = 0;
        int count = 0;
        
        for (ProgressEntry entry : entries) {
            totalWeight += entry.getWeight();
            totalBodyFat += entry.getBodyFatPercentage();
            totalMuscle += entry.getMuscleMass();
            count++;
        }
        
        averages.put("weight", totalWeight / count);
        averages.put("bodyFat", totalBodyFat / count);
        averages.put("muscle", totalMuscle / count);
        
        return averages;
    }
    
    public static class ProgressEntry implements Serializable {
        private LocalDate date;
        private double weight;
        private double bodyFatPercentage;
        private double muscleMass;
        private int restingHeartRate;
        private String notes;
        
        public ProgressEntry(LocalDate date, double weight, double bodyFatPercentage, 
                            double muscleMass, int restingHeartRate, String notes) {
            this.date = date;
            this.weight = weight;
            this.bodyFatPercentage = bodyFatPercentage;
            this.muscleMass = muscleMass;
            this.restingHeartRate = restingHeartRate;
            this.notes = notes;
        }
        
        public LocalDate getDate() { return date; }
        public double getWeight() { return weight; }
        public double getBodyFatPercentage() { return bodyFatPercentage; }
        public double getMuscleMass() { return muscleMass; }
        public int getRestingHeartRate() { return restingHeartRate; }
        public String getNotes() { return notes; }
    }
}