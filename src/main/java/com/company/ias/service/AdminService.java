package com.company.ias.service;

import com.company.ias.entity.Admin;
import com.google.cloud.firestore.*;
import io.jmix.core.DataManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;

/**
 * Service for managing Admin entities with Firestore integration
 */
@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);
    private static final String COLLECTION_NAME = "Admins";

    @Autowired
    private Firestore firestore;

    @Autowired
    private DataManager dataManager;

    /**
     * Save admin to both Firestore and local database
     */
    public Admin save(Admin admin) {
        try {
            // Save to local database first
            Admin savedAdmin = dataManager.save(admin);

            // Prepare data for Firestore
            Map<String, Object> adminData = new HashMap<>();
            adminData.put("admin_name", savedAdmin.getAdminName());
            adminData.put("email", savedAdmin.getEmail());
            adminData.put("password", savedAdmin.getPassword());
            adminData.put("role", savedAdmin.getRole());

            // Save to Firestore
            DocumentReference docRef;
            if (savedAdmin.getFirestoreId() != null && !savedAdmin.getFirestoreId().isEmpty()) {
                // Update existing document
                docRef = firestore.collection(COLLECTION_NAME).document(savedAdmin.getFirestoreId());
                docRef.set(adminData).get();
            } else {
                // Create new document
                docRef = firestore.collection(COLLECTION_NAME).document();
                docRef.set(adminData).get();

                // Update local entity with Firestore ID
                savedAdmin.setFirestoreId(docRef.getId());
                savedAdmin = dataManager.save(savedAdmin);
            }

            log.info("Admin saved successfully: {} with Firestore ID: {}", savedAdmin.getEmail(), savedAdmin.getFirestoreId());
            return savedAdmin;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error saving admin to Firestore", e);
            throw new RuntimeException("Failed to save admin", e);
        }
    }

    /**
     * Load admin from Firestore by ID
     */
    public Admin loadFromFirestore(String firestoreId) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(firestoreId);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                Admin admin = dataManager.create(Admin.class);
                admin.setFirestoreId(document.getId());
                admin.setAdminName(document.getString("admin_name"));
                admin.setEmail(document.getString("email"));
                admin.setPassword(document.getString("password"));
                admin.setRole(document.getString("role"));

                return dataManager.save(admin);
            }
            return null;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error loading admin from Firestore", e);
            throw new RuntimeException("Failed to load admin", e);
        }
    }

    /**
     * Sync all admins from Firestore to local database
     */
    public List<Admin> syncFromFirestore() {
        List<Admin> admins = new ArrayList<>();
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            QuerySnapshot querySnapshot = collection.get().get();

            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                try {
                    // Check if already exists locally
                    List<Admin> existing = dataManager.load(Admin.class)
                            .query("select a from Admin a where a.firestoreId = :firestoreId")
                            .parameter("firestoreId", document.getId())
                            .list();

                    Admin admin;
                    if (existing.isEmpty()) {
                        admin = dataManager.create(Admin.class);
                    } else {
                        admin = existing.get(0);
                    }

                    admin.setFirestoreId(document.getId());

                    // Get values from Firestore with validation
                    String adminName = document.getString("admin_name");
                    String email = document.getString("email");
                    String password = document.getString("password");
                    String role = document.getString("role");

                    // Validate required fields
                    if (adminName == null || adminName.trim().isEmpty()) {
                        log.warn("Skipping admin document {} - missing admin_name", document.getId());
                        continue;
                    }
                    if (email == null || email.trim().isEmpty()) {
                        log.warn("Skipping admin document {} - missing email", document.getId());
                        continue;
                    }
                    if (password == null || password.trim().isEmpty()) {
                        log.warn("Skipping admin document {} - missing password", document.getId());
                        continue;
                    }
                    if (role == null || role.trim().isEmpty()) {
                        log.warn("Skipping admin document {} - missing role", document.getId());
                        continue;
                    }

                    admin.setAdminName(adminName);
                    admin.setEmail(email);
                    admin.setPassword(password);
                    admin.setRole(role);

                    admins.add(dataManager.save(admin));

                } catch (Exception e) {
                    log.error("Error syncing admin document {}: {}", document.getId(), e.getMessage());
                    // Continue with next document instead of failing completely
                }
            }

            log.info("Synced {} admins from Firestore", admins.size());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error syncing admins from Firestore", e);
            throw new RuntimeException("Failed to sync admins", e);
        }

        return admins;
    }

    /**
     * Delete admin from both Firestore and local database
     */
    public void delete(Admin admin) {
        try {
            if (admin.getFirestoreId() != null && !admin.getFirestoreId().isEmpty()) {
                firestore.collection(COLLECTION_NAME).document(admin.getFirestoreId()).delete().get();
            }
            dataManager.remove(admin);
            log.info("Admin deleted successfully: {}", admin.getEmail());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error deleting admin from Firestore", e);
            throw new RuntimeException("Failed to delete admin", e);
        }
    }

    /**
     * Find admin by email
     */
    public Admin findByEmail(String email) {
        return dataManager.load(Admin.class)
                .query("select a from Admin a where a.email = :email")
                .parameter("email", email)
                .optional()
                .orElse(null);
    }
}

