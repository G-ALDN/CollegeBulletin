package edu.metrostate.bulletin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
public class ContentCreator extends Account {

    public ContentCreator(String accountId, String name, String email, String password, String role) {
        super(accountId, name, email, password, role);
        // TODO Auto-generated constructor stub
    }

    public ContentCreator() {

    }
    // ContentCreator-specific fields and methods
}
