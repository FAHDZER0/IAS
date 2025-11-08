package com.company.ias.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Utility service for synchronizing all data from Firestore to local database
 */
@Service
public class FirestoreSyncService {

    private static final Logger log = LoggerFactory.getLogger(FirestoreSyncService.class);

    @Autowired
    private AdminService adminService;

    @Autowired
    private ApplicantService applicantService;

    @Autowired
    private FormService formService;

    @Autowired
    private ReviewService reviewService;

    /**
     * Sync all collections from Firestore in the correct order
     * (to handle references properly)
     */
    public void syncAll() {
        log.info("Starting full sync from Firestore...");

        try {
            // Sync base entities first (no dependencies)
            log.info("Syncing Admins...");
            adminService.syncFromFirestore();

            log.info("Syncing Applicants...");
            applicantService.syncFromFirestore();

            // Sync Forms (depends on Applicants)
            log.info("Syncing Forms...");
            formService.syncFromFirestore();

            // Sync Reviews (depends on Admins and Forms)
            log.info("Syncing Reviews...");
            reviewService.syncFromFirestore();

            log.info("Full sync completed successfully!");

        } catch (Exception e) {
            log.error("Error during full sync", e);
            throw new RuntimeException("Failed to sync data from Firestore", e);
        }
    }

    /**
     * Sync only Admins collection
     */
    public void syncAdmins() {
        log.info("Syncing Admins from Firestore...");
        adminService.syncFromFirestore();
        log.info("Admins sync completed");
    }

    /**
     * Sync only Applicants collection
     */
    public void syncApplicants() {
        log.info("Syncing Applicants from Firestore...");
        applicantService.syncFromFirestore();
        log.info("Applicants sync completed");
    }

    /**
     * Sync only Forms collection
     */
    public void syncForms() {
        log.info("Syncing Forms from Firestore...");
        formService.syncFromFirestore();
        log.info("Forms sync completed");
    }

    /**
     * Sync only Reviews collection
     */
    public void syncReviews() {
        log.info("Syncing Reviews from Firestore...");
        reviewService.syncFromFirestore();
        log.info("Reviews sync completed");
    }
}

