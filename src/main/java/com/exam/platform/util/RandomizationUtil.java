package com.exam.platform.util;

import java.util.*;

public class RandomizationUtil {
    
    /**
     * Shuffles a list randomly
     */
    public static <T> List<T> shuffle(List<T> list) {
        List<T> shuffled = new ArrayList<>(list);
        Collections.shuffle(shuffled);
        return shuffled;
    }

    /**
     * Shuffles options and returns a map of original position to new position
     * Returns: Map with keys "A", "B", "C", "D" and values as the shuffled options
     */
    public static Map<String, String> shuffleOptions(String optionA, String optionB, String optionC, String optionD) {
        List<Option> options = new ArrayList<>();
        options.add(new Option("A", optionA));
        options.add(new Option("B", optionB));
        options.add(new Option("C", optionC));
        options.add(new Option("D", optionD));
        
        Collections.shuffle(options);
        
        Map<String, String> shuffled = new LinkedHashMap<>();
        shuffled.put("A", options.get(0).value);
        shuffled.put("B", options.get(1).value);
        shuffled.put("C", options.get(2).value);
        shuffled.put("D", options.get(3).value);
        
        return shuffled;
    }

    /**
     * Maps the correct answer to the new position after shuffling
     */
    public static String mapCorrectAnswer(String originalAnswer, Map<String, String> shuffledOptions, 
                                          String originalA, String originalB, String originalC, String originalD) {
        // Find which original option matches the correct answer
        String originalCorrectValue = null;
        if ("A".equals(originalAnswer)) {
            originalCorrectValue = originalA;
        } else if ("B".equals(originalAnswer)) {
            originalCorrectValue = originalB;
        } else if ("C".equals(originalAnswer)) {
            originalCorrectValue = originalC;
        } else if ("D".equals(originalAnswer)) {
            originalCorrectValue = originalD;
        }
        
        // Find the new position
        for (Map.Entry<String, String> entry : shuffledOptions.entrySet()) {
            if (entry.getValue().equals(originalCorrectValue)) {
                return entry.getKey();
            }
        }
        
        return originalAnswer; // Fallback
    }

    private static class Option {
        String key;
        String value;
        
        Option(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }
}
