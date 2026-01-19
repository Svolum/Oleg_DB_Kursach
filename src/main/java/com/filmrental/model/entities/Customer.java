package com.filmrental.model.entities;

public class Customer {
    private int customerId;
    private String customerName;
    private String customerMiddlename;
    private String customerLastname;
    private String passportSeriesAndNumber;
    private String address;
    private String phoneNumber;

    public Customer() {}

    public Customer(int customerId, String customerName, String customerMiddlename,
                    String customerLastname, String passportSeriesAndNumber,
                    String address, String phoneNumber) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerMiddlename = customerMiddlename;
        this.customerLastname = customerLastname;
        this.passportSeriesAndNumber = passportSeriesAndNumber;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerMiddlename() { return customerMiddlename; }
    public void setCustomerMiddlename(String customerMiddlename) { this.customerMiddlename = customerMiddlename; }

    public String getCustomerLastname() { return customerLastname; }
    public void setCustomerLastname(String customerLastname) { this.customerLastname = customerLastname; }

    public String getPassportSeriesAndNumber() { return passportSeriesAndNumber; }
    public void setPassportSeriesAndNumber(String passportSeriesAndNumber) { this.passportSeriesAndNumber = passportSeriesAndNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}