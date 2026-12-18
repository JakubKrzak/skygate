package com.bush.skygate.passenger;

/**
 * Passenger category by age. Each type accepts a fixed age range in full years.
 */
public enum PassengerType {
    ADT(12, Integer.MAX_VALUE),
    CHD(2, 11),
    INF(0, 1);

    private final int minAge;
    private final int maxAge;

    PassengerType(int minAge, int maxAge) {
        this.minAge = minAge;
        this.maxAge = maxAge;
    }

    /**
     * Checks whether the age falls within this type's range; both bounds are inclusive.
     *
     * @param age age in full years
     */
    boolean matchesAge(int age) {
        return age >= minAge && age <= maxAge;
    }
}
