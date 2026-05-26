package com.rk.bt2.dto.request;

public class CustomerRequest {

    private String name;
    private String email;

    public CustomerRequest() {
    }

    public CustomerRequest(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public CustomerRequest setName(String name) {
        this.name = name;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public CustomerRequest setEmail(String email) {
        this.email = email;
        return this;
    }
}