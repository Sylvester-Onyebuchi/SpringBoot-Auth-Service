package com.sylvester.auth_implementation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "user_entity")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;
    @Column( nullable = false, name = "first_name")
    private String firstName;
    @Column( nullable = false, name = "last_name")
    private String lastName;
    @Column(unique = true, nullable = false, name = "email")
    private String email;
    @Column(name = "password", nullable = false)
    private String password;
    boolean enabled;
    @Column(name = "verification_code")
    String verificationCode;
    @Column(name = "code_expiration")
    private Instant codeExpiration;
    @Column(name = "reset_password_token")
    private String resetPasswordToken;
    @Column(name = "reset_password_expiration")
    private Instant resetPasswordExpiration;
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_entity_roles",
            joinColumns = @JoinColumn(name = "user_entity_id"),
            inverseJoinColumns = @JoinColumn(name = "roles_id")
    )
    private Set<Role> roles = new HashSet<>();
    @CreationTimestamp
    @Column(name = "created_date")
    private LocalDateTime createdDate;
    @UpdateTimestamp
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;


    @PrePersist
    public void prePersist() {
        createdDate = LocalDateTime.now();
    }
    @PreUpdate
    public void preUpdate() {
        lastModifiedDate = LocalDateTime.now();
    }
}
