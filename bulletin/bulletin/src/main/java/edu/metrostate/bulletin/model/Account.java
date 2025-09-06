package edu.metrostate.bulletin.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;

@Table
@Entity
public class Account {
    @Id
    @Column(name = "accountid") // Explicitly map to your database column
    @JsonProperty("accountid") // Explicitly set JSON property name
    private String accountid;
    private String name;
    private String email;
    private String password;
    private String role;

    // No-argument constructor (REQUIRED by JPA)
    public Account() {
    }

    // Add constructor with required fields
    public Account(String accountid, String name, String email, String password, String role) {
        this.accountid = accountid;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getAccountId() {
        return accountid;
    }

    public void setAccountId(String accountid) {
        this.accountid = accountid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

//    public boolean login(String inputAccountId, String inputPassword) {
//        return this.accountid.equals(inputAccountId) && this.password.equals(inputPassword);
//    }

    @Override
    public String toString() {
        return "Account {" +
                ", accountid='" + accountid + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" + // Never expose passwords in logs
                ", role='" + role + '\'' +
                '}';
    }

}
