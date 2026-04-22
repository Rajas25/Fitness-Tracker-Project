// database/DataManager.java
package database;

import models.User;
import java.io.*;

public class DataManager {
    private static final String DATA_FILE = "fitness_tracker_data.ser";
    
    public void saveUser(User user) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(user);
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }
    
    public User loadUser() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return new User();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (User) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading user data: " + e.getMessage());
            return new User();
        }
    }
}