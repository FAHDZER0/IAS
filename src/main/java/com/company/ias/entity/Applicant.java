package com.company.ias.entity;

import io.jmix.core.entity.annotation.JmixGeneratedValue;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Applicant entity representing Applicants collection in Firestore
 */
@JmixEntity
@Table(name = "APPLICANT", indexes = {
        @Index(name = "IDX_APPLICANT_EMAIL", columnList = "EMAIL", unique = true)
})
@Entity
public class Applicant {

    @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    @Id
    private UUID id;

    @Column(name = "FIRESTORE_ID")
    private String firestoreId;

    @NotNull
    @Column(name = "FNAME", nullable = false)
    private String fname;

    @InstanceName
    @NotNull
    @Column(name = "LNAME", nullable = false)
    private String lname;

    @Email
    @NotNull
    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @NotNull
    @Column(name = "PASSWORD_", nullable = false)
    private String password;

    @Column(name = "BIRTH_DATE")
    private LocalDate birthDate;

    @Column(name = "NATIONALITY")
    private String nationality;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    public String getFirestoreId() {
        return firestoreId;
    }

    public void setFirestoreId(String firestoreId) {
        this.firestoreId = firestoreId;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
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

    public String getLname() {
        return lname;
    }

    public void setLname(String lname) {
        this.lname = lname;
    }

    public String getFname() {
        return fname;
    }

    public void setFname(String fname) {
        this.fname = fname;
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

