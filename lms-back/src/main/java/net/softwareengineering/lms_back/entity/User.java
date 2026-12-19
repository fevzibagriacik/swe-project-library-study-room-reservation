package net.softwareengineering.lms_back.entity;

import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Entity 
@Table(name = "users") 
public class User {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "email_id", nullable=false, unique=true)
    private String email;
        
    
    // NFR-05: only the BCrypt hash is stored, never the password itself.
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // REQ-S-21 (KAN-49): a block ends only when staff remove it. The default lets the column be
    // added to an existing database.
    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean blocked;

    // "First Last", as shown in booking lists and searched by the staff member filter (KAN-47).
    // Not a getter, so it is not taken for a stored property.
    public String fullName() {
        return firstName + " " + lastName;
    }

    // KAN-47 and screen 09 (KAN-49): the name or the email contains the text, case ignored.
    public boolean matches(String text) {
        String part = text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
        return fullName().toLowerCase(Locale.ROOT).contains(part)
                || email.toLowerCase(Locale.ROOT).contains(part);
    }
}
