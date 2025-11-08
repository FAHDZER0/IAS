package com.company.ias.entity;

import io.jmix.core.entity.annotation.JmixGeneratedValue;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Review entity representing Review collection in Firestore
 */
@JmixEntity
@Table(name = "REVIEW")
@Entity
public class Review {

    @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    @Id
    private UUID id;

    @Column(name = "FIRESTORE_ID")
    private String firestoreId;

    @NotNull
    @JoinColumn(name = "ADMIN_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Admin admin;

    @NotNull
    @JoinColumn(name = "FORM_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Form form;

    @Lob
    @Column(name = "COMMENTS")
    private String comments;

    @Column(name = "REVIEW_STATUS")
    private String reviewStatus;

    @Column(name = "REVIEWED_AT")
    private LocalDateTime reviewedAt;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    public String getFirestoreId() {
        return firestoreId;
    }

    public void setFirestoreId(String firestoreId) {
        this.firestoreId = firestoreId;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Form getForm() {
        return form;
    }

    public void setForm(Form form) {
        this.form = form;
    }

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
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

    @InstanceName
    public String getInstanceName() {
        return String.format("Review by %s", admin != null ? admin.getAdminName() : "Unknown");
    }
}

