package edu.metrostate.bulletin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class Admin extends Account {

    public Admin(String accountId, String name, String email, String password, String role) {
        super(accountId, name, email, password, role);
        // TODO Auto-generated constructor stub
    }

    public Admin() {

    }
    // Admin-specific fields and methods
}
