package com.dyad.orangehrm.data;

/** The name details used to create or update an employee. */
public record Employee(String firstName, String middleName, String lastName) {

    /** Matches the "First (& Middle) Name" column of the Employee List table. */
    public String firstAndMiddleName() {
        return (firstName + " " + middleName).trim();
    }
}
