package com.qa.webshop.utils;

import com.github.javafaker.Faker;
import com.qa.webshop.models.CheckoutDetails;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;

/**
 * Utility for generating realistic but fake test data.
 *
 * Uses JavaFaker to create randomized data per test run, avoiding
 * state-related failures caused by reusing the same test data repeatedly.
 *
 * For reproducible failures, the seed-based Faker constructor can be used.
 */
public class TestDataUtil {

    private static final Logger log = LogManager.getLogger(TestDataUtil.class);
    private static final Faker faker = new Faker(new Locale("en-US"));

    private TestDataUtil() {}

    /**
     * Generates a complete set of US-based checkout details with random data.
     * Country is hardcoded to "United States" for compatibility with the demo site.
     */
    public static CheckoutDetails generateCheckoutDetails() {
        CheckoutDetails details = CheckoutDetails.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .email(faker.internet().emailAddress())
            .company(faker.company().name())
            .country("United States")
            .state("California")  // Hardcoded — demo site may not support all states
            .city(faker.address().city())
            .address(faker.address().streetAddress())
            .zip(faker.address().zipCode().substring(0, 5))  // Ensure 5-digit ZIP
            .phone(faker.phoneNumber().phoneNumber())
            .build();

        log.debug("Generated checkout details: {}", details);
        return details;
    }

    /**
     * Returns a randomized product search keyword from a curated list.
     */
    public static String randomSearchKeyword() {
        String[] keywords = {"computer", "laptop", "book", "camera", "phone"};
        return keywords[faker.random().nextInt(keywords.length)];
    }

    /**
     * Generates a random email address (useful for negative login tests).
     */
    public static String randomEmail() {
        return faker.internet().emailAddress();
    }

    /**
     * Generates a random password string (non-conformant — use for negative tests).
     */
    public static String randomPassword() {
        return faker.internet().password(8, 16, true, true);
    }

    /**
     * Generates a valid-format but incorrect credential pair.
     */
    public static String[] invalidCredentials() {
        return new String[]{ randomEmail(), randomPassword() };
    }
}
