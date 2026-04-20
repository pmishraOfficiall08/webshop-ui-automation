package com.qa.webshop.models;

/**
 * Data model representing the details required to complete checkout.
 *
 * Populated from:
 * - YAML config (default values)
 * - DataProvider (for data-driven tests)
 * - JavaFaker (for dynamic data generation)
 */
public class CheckoutDetails {

    private String firstName;
    private String lastName;
    private String email;
    private String company;
    private String country;
    private String state;
    private String city;
    private String address;
    private String zip;
    private String phone;

    // ===== Private constructor — use Builder =====
    private CheckoutDetails() {}

    // ===== Getters =====

    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getEmail()     { return email; }
    public String getCompany()   { return company; }
    public String getCountry()   { return country; }
    public String getState()     { return state; }
    public String getCity()      { return city; }
    public String getAddress()   { return address; }
    public String getZip()       { return zip; }
    public String getPhone()     { return phone; }

    // ===== Builder =====

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for constructing CheckoutDetails.
     *
     * Example:
     *   CheckoutDetails details = CheckoutDetails.builder()
     *       .firstName("John")
     *       .lastName("Doe")
     *       .country("United States")
     *       .build();
     */
    public static class Builder {
        private final CheckoutDetails details = new CheckoutDetails();

        public Builder firstName(String v)  { details.firstName = v; return this; }
        public Builder lastName(String v)   { details.lastName  = v; return this; }
        public Builder email(String v)      { details.email     = v; return this; }
        public Builder company(String v)    { details.company   = v; return this; }
        public Builder country(String v)    { details.country   = v; return this; }
        public Builder state(String v)      { details.state     = v; return this; }
        public Builder city(String v)       { details.city      = v; return this; }
        public Builder address(String v)    { details.address   = v; return this; }
        public Builder zip(String v)        { details.zip       = v; return this; }
        public Builder phone(String v)      { details.phone     = v; return this; }

        public CheckoutDetails build()      { return details; }
    }

    /**
     * Factory method: constructs a CheckoutDetails from the YAML config.
     */
    public static CheckoutDetails fromConfig() {
        com.qa.webshop.config.AppConfig.Checkout c =
            com.qa.webshop.config.ConfigLoader.getInstance().getConfig().getCheckout();

        return builder()
            .firstName(c.getFirstName())
            .lastName(c.getLastName())
            .email(c.getEmail())
            .company(c.getCompany())
            .country(c.getCountry())
            .state(c.getState())
            .city(c.getCity())
            .address(c.getAddress())
            .zip(c.getZip())
            .phone(c.getPhone())
            .build();
    }

    @Override
    public String toString() {
        return String.format("CheckoutDetails{name='%s %s', email='%s', country='%s', city='%s'}",
            firstName, lastName, email, country, city);
    }
}
