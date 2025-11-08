package com.company.ias.service;

import com.company.ias.entity.Applicant;
import com.company.ias.entity.Form;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;
import io.jmix.core.DataManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * Service for managing Form entities with Firestore integration
 */
@Service
public class FormService {

    private static final Logger log = LoggerFactory.getLogger(FormService.class);
    private static final String COLLECTION_NAME = "Forms";

    @Autowired
    private Firestore firestore;

    @Autowired
    private DataManager dataManager;

    /**
     * Save form to both Firestore and local database
     */
    public Form save(Form form) {
        try {
            // Save to local database first
            Form savedForm = dataManager.save(form);

            // Prepare data for Firestore
            Map<String, Object> formData = new HashMap<>();
            formData.put("form_name", savedForm.getFormName());

            if (savedForm.getDescription() != null) {
                formData.put("description", savedForm.getDescription());
            }
            if (savedForm.getContent() != null) {
                formData.put("content", savedForm.getContent());
            }
            if (savedForm.getFormData() != null) {
                formData.put("form_data", savedForm.getFormData());
            }
            if (savedForm.getStatus() != null) {
                formData.put("status", savedForm.getStatus());
            }
            if (savedForm.getFormVersion() != null) {
                formData.put("version", savedForm.getFormVersion());
            }
            if (savedForm.getCreatedAt() != null) {
                Instant instant = savedForm.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant();
                formData.put("created_at", Timestamp.of(Date.from(instant)));
            }
            if (savedForm.getSubmittedAt() != null) {
                Instant instant = savedForm.getSubmittedAt().atZone(ZoneId.systemDefault()).toInstant();
                formData.put("submitted_at", Timestamp.of(Date.from(instant)));
            }

            // Handle applicant reference
            if (savedForm.getApplicant() != null && savedForm.getApplicant().getFirestoreId() != null) {
                DocumentReference applicantRef = firestore.collection("Applicants")
                        .document(savedForm.getApplicant().getFirestoreId());
                formData.put("Applicant_id", applicantRef);
            }

            // Save to Firestore
            DocumentReference docRef;
            if (savedForm.getFirestoreId() != null && !savedForm.getFirestoreId().isEmpty()) {
                // Update existing document
                docRef = firestore.collection(COLLECTION_NAME).document(savedForm.getFirestoreId());
                docRef.set(formData).get();
            } else {
                // Create new document
                docRef = firestore.collection(COLLECTION_NAME).document();
                docRef.set(formData).get();

                // Update local entity with Firestore ID
                savedForm.setFirestoreId(docRef.getId());
                savedForm = dataManager.save(savedForm);
            }

            log.info("Form saved successfully: {} with Firestore ID: {}", savedForm.getFormName(), savedForm.getFirestoreId());
            return savedForm;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error saving form to Firestore", e);
            throw new RuntimeException("Failed to save form", e);
        }
    }

    /**
     * Load form from Firestore by ID
     */
    public Form loadFromFirestore(String firestoreId) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(firestoreId);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                Form form = dataManager.create(Form.class);
                form.setFirestoreId(document.getId());
                form.setFormName(document.getString("form_name"));
                form.setDescription(document.getString("description"));
                form.setContent(document.getString("content"));
                form.setFormData(document.getString("form_data"));
                form.setStatus(document.getString("status"));
                form.setFormVersion(document.getString("version"));

                Timestamp createdAt = document.getTimestamp("created_at");
                if (createdAt != null) {
                    form.setCreatedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(createdAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                Timestamp submittedAt = document.getTimestamp("submitted_at");
                if (submittedAt != null) {
                    form.setSubmittedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(submittedAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                // Handle applicant reference
                DocumentReference applicantRef = (DocumentReference) document.get("Applicant_id");
                if (applicantRef != null) {
                    String applicantFirestoreId = applicantRef.getId();
                    List<Applicant> applicants = dataManager.load(Applicant.class)
                            .query("select a from Applicant a where a.firestoreId = :firestoreId")
                            .parameter("firestoreId", applicantFirestoreId)
                            .list();
                    if (!applicants.isEmpty()) {
                        form.setApplicant(applicants.get(0));
                    }
                }

                return dataManager.save(form);
            }
            return null;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error loading form from Firestore", e);
            throw new RuntimeException("Failed to load form", e);
        }
    }

    /**
     * Sync all forms from Firestore to local database
     */
    public List<Form> syncFromFirestore() {
        List<Form> forms = new ArrayList<>();
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            QuerySnapshot querySnapshot = collection.get().get();

            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                // Check if already exists locally
                List<Form> existing = dataManager.load(Form.class)
                        .query("select f from Form f where f.firestoreId = :firestoreId")
                        .parameter("firestoreId", document.getId())
                        .list();

                Form form;
                if (existing.isEmpty()) {
                    form = dataManager.create(Form.class);
                } else {
                    form = existing.get(0);
                }

                form.setFirestoreId(document.getId());
                form.setFormName(document.getString("form_name"));
                form.setDescription(document.getString("description"));
                form.setContent(document.getString("content"));
                form.setFormData(document.getString("form_data"));
                form.setStatus(document.getString("status"));
                form.setFormVersion(document.getString("version"));

                Timestamp createdAt = document.getTimestamp("created_at");
                if (createdAt != null) {
                    form.setCreatedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(createdAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                Timestamp submittedAt = document.getTimestamp("submitted_at");
                if (submittedAt != null) {
                    form.setSubmittedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(submittedAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                // Handle applicant reference
                DocumentReference applicantRef = (DocumentReference) document.get("Applicant_id");
                if (applicantRef != null) {
                    String applicantFirestoreId = applicantRef.getId();
                    List<Applicant> applicants = dataManager.load(Applicant.class)
                            .query("select a from Applicant a where a.firestoreId = :firestoreId")
                            .parameter("firestoreId", applicantFirestoreId)
                            .list();
                    if (!applicants.isEmpty()) {
                        form.setApplicant(applicants.get(0));
                    }
                }

                forms.add(dataManager.save(form));
            }

            log.info("Synced {} forms from Firestore", forms.size());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error syncing forms from Firestore", e);
            throw new RuntimeException("Failed to sync forms", e);
        }

        return forms;
    }

    /**
     * Delete form from both Firestore and local database
     */
    public void delete(Form form) {
        try {
            if (form.getFirestoreId() != null && !form.getFirestoreId().isEmpty()) {
                firestore.collection(COLLECTION_NAME).document(form.getFirestoreId()).delete().get();
            }
            dataManager.remove(form);
            log.info("Form deleted successfully: {}", form.getFormName());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error deleting form from Firestore", e);
            throw new RuntimeException("Failed to delete form", e);
        }
    }

    /**
     * Find forms by applicant
     */
    public List<Form> findByApplicant(Applicant applicant) {
        return dataManager.load(Form.class)
                .query("select f from Form f where f.applicant = :applicant")
                .parameter("applicant", applicant)
                .list();
    }

    /**
     * Find forms by status
     */
    public List<Form> findByStatus(String status) {
        return dataManager.load(Form.class)
                .query("select f from Form f where f.status = :status")
                .parameter("status", status)
                .list();
    }
}

