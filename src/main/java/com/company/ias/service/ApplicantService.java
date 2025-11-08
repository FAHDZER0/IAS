package com.company.ias.service;

import com.company.ias.entity.Applicant;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;
import io.jmix.core.DataManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * Service for managing Applicant entities with Firestore integration
 */
@Service
public class ApplicantService {

    private static final Logger log = LoggerFactory.getLogger(ApplicantService.class);
    private static final String COLLECTION_NAME = "Applicants";

    @Autowired
    private Firestore firestore;

    @Autowired
    private DataManager dataManager;

    /**
     * Save applicant to both Firestore and local database
     */
    public Applicant save(Applicant applicant) {
        try {
            // Save to local database first
            Applicant savedApplicant = dataManager.save(applicant);

            // Prepare data for Firestore
            Map<String, Object> applicantData = new HashMap<>();
            applicantData.put("Fname", savedApplicant.getFname());
            applicantData.put("Lname", savedApplicant.getLname());
            applicantData.put("email", savedApplicant.getEmail());
            applicantData.put("password", savedApplicant.getPassword());

            if (savedApplicant.getBirthDate() != null) {
                Instant instant = savedApplicant.getBirthDate().atStartOfDay(ZoneId.systemDefault()).toInstant();
                applicantData.put("Birth_date", Timestamp.of(Date.from(instant)));
            }

            if (savedApplicant.getNationality() != null) {
                applicantData.put("nationality", savedApplicant.getNationality());
            }

            // Save to Firestore
            DocumentReference docRef;
            if (savedApplicant.getFirestoreId() != null && !savedApplicant.getFirestoreId().isEmpty()) {
                // Update existing document
                docRef = firestore.collection(COLLECTION_NAME).document(savedApplicant.getFirestoreId());
                docRef.set(applicantData).get();
            } else {
                // Create new document
                docRef = firestore.collection(COLLECTION_NAME).document();
                docRef.set(applicantData).get();

                // Update local entity with Firestore ID
                savedApplicant.setFirestoreId(docRef.getId());
                savedApplicant = dataManager.save(savedApplicant);
            }

            log.info("Applicant saved successfully: {} with Firestore ID: {}", savedApplicant.getEmail(), savedApplicant.getFirestoreId());
            return savedApplicant;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error saving applicant to Firestore", e);
            throw new RuntimeException("Failed to save applicant", e);
        }
    }

    /**
     * Load applicant from Firestore by ID
     */
    public Applicant loadFromFirestore(String firestoreId) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(firestoreId);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                Applicant applicant = dataManager.create(Applicant.class);
                applicant.setFirestoreId(document.getId());
                applicant.setFname(document.getString("Fname"));
                applicant.setLname(document.getString("Lname"));
                applicant.setEmail(document.getString("email"));
                applicant.setPassword(document.getString("password"));

                Timestamp birthDate = document.getTimestamp("Birth_date");
                if (birthDate != null) {
                    applicant.setBirthDate(LocalDate.ofInstant(
                            Instant.ofEpochSecond(birthDate.getSeconds()),
                            ZoneId.systemDefault()));
                }

                applicant.setNationality(document.getString("nationality"));

                return dataManager.save(applicant);
            }
            return null;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error loading applicant from Firestore", e);
            throw new RuntimeException("Failed to load applicant", e);
        }
    }

    /**
     * Sync all applicants from Firestore to local database
     */
    public List<Applicant> syncFromFirestore() {
        List<Applicant> applicants = new ArrayList<>();
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            QuerySnapshot querySnapshot = collection.get().get();

            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                // Check if already exists locally
                List<Applicant> existing = dataManager.load(Applicant.class)
                        .query("select a from Applicant a where a.firestoreId = :firestoreId")
                        .parameter("firestoreId", document.getId())
                        .list();

                Applicant applicant;
                if (existing.isEmpty()) {
                    applicant = dataManager.create(Applicant.class);
                } else {
                    applicant = existing.get(0);
                }

                applicant.setFirestoreId(document.getId());
                applicant.setFname(document.getString("Fname"));
                applicant.setLname(document.getString("Lname"));
                applicant.setEmail(document.getString("email"));
                applicant.setPassword(document.getString("password"));

                Timestamp birthDate = document.getTimestamp("Birth_date");
                if (birthDate != null) {
                    applicant.setBirthDate(LocalDate.ofInstant(
                            Instant.ofEpochSecond(birthDate.getSeconds()),
                            ZoneId.systemDefault()));
                }

                applicant.setNationality(document.getString("nationality"));

                applicants.add(dataManager.save(applicant));
            }

            log.info("Synced {} applicants from Firestore", applicants.size());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error syncing applicants from Firestore", e);
            throw new RuntimeException("Failed to sync applicants", e);
        }

        return applicants;
    }

    /**
     * Delete applicant from both Firestore and local database
     */
    public void delete(Applicant applicant) {
        try {
            if (applicant.getFirestoreId() != null && !applicant.getFirestoreId().isEmpty()) {
                firestore.collection(COLLECTION_NAME).document(applicant.getFirestoreId()).delete().get();
            }
            dataManager.remove(applicant);
            log.info("Applicant deleted successfully: {}", applicant.getEmail());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error deleting applicant from Firestore", e);
            throw new RuntimeException("Failed to delete applicant", e);
        }
    }

    /**
     * Find applicant by email
     */
    public Applicant findByEmail(String email) {
        return dataManager.load(Applicant.class)
                .query("select a from Applicant a where a.email = :email")
                .parameter("email", email)
                .optional()
                .orElse(null);
    }
}

