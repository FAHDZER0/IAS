package com.company.ias.entity;

import io.jmix.core.entity.annotation.JmixGeneratedValue;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Admin entity representing Admins collection in Firestore
 */
@JmixEntity
@Table(name = "ADMIN", indexes = {
        @Index(name = "IDX_ADMIN_EMAIL", columnList = "EMAIL", unique = true)
})
@Entity
public class Admin {

    @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    @Id
    private UUID id;

    @Column(name = "FIRESTORE_ID")
    private String firestoreId;

    @InstanceName
    @NotNull
    @Column(name = "ADMIN_NAME", nullable = false)
    private String adminName;

    @Email
    @NotNull
    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @NotNull
    @Column(name = "PASSWORD_", nullable = false)
    private String password;

    @NotNull
    @Column(name = "ROLE_", nullable = false)
    private String role;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    public String getFirestoreId() {
        return firestoreId;
    }

    public void setFirestoreId(String firestoreId) {
        this.firestoreId = firestoreId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}

