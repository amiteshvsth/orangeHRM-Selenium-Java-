package com.dyad.orangehrm.data;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds employee names that are unique per run, so the test never collides
 * with records other people create on the shared public demo site.
 */
public final class EmployeeDataFactory {

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final int SUFFIX_LENGTH = 6;

    private EmployeeDataFactory() {
    }

    public static Employee newEmployee() {
        String suffix = randomSuffix();
        return new Employee("Dyad" + suffix, "Auto", "Tester" + suffix);
    }

    /** Keeps the first name and gives the employee a new middle and last name, so every changed field is checked. */
    public static Employee updatedVersionOf(Employee original) {
        return new Employee(original.firstName(), "Updated", "Edited" + randomSuffix());
    }

    private static String randomSuffix() {
        StringBuilder suffix = new StringBuilder(SUFFIX_LENGTH);
        for (int i = 0; i < SUFFIX_LENGTH; i++) {
            suffix.append(LETTERS.charAt(ThreadLocalRandom.current().nextInt(LETTERS.length())));
        }
        return suffix.toString();
    }
}
