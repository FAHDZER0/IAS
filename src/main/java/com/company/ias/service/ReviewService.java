package com.company.ias.service;

import com.company.ias.entity.Admin;
import com.company.ias.entity.Form;
import com.company.ias.entity.Review;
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
 * Service for managing Review entities with Firestore integration
 */
@Service
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);
    private static final String COLLECTION_NAME = "Review";

    @Autowired
    private Firestore firestore;

    @Autowired
    private DataManager dataManager;

    /**
     * Save review to both Firestore and local database
     */
    public Review save(Review review) {
        try {
            // Save to local database first
            Review savedReview = dataManager.save(review);

            // Prepare data for Firestore
            Map<String, Object> reviewData = new HashMap<>();

            if (savedReview.getComments() != null) {
                reviewData.put("comments", savedReview.getComments());
            }
            if (savedReview.getReviewStatus() != null) {
                reviewData.put("review_status", savedReview.getReviewStatus());
            }
            if (savedReview.getReviewedAt() != null) {
                Instant instant = savedReview.getReviewedAt().atZone(ZoneId.systemDefault()).toInstant();
                reviewData.put("reviewed_at", Timestamp.of(Date.from(instant)));
            }

            // Handle admin reference
            if (savedReview.getAdmin() != null && savedReview.getAdmin().getFirestoreId() != null) {
                DocumentReference adminRef = firestore.collection("Admins")
                        .document(savedReview.getAdmin().getFirestoreId());
                reviewData.put("Admin_id", adminRef);
            }

            // Handle form reference
            if (savedReview.getForm() != null && savedReview.getForm().getFirestoreId() != null) {
                DocumentReference formRef = firestore.collection("Forms")
                        .document(savedReview.getForm().getFirestoreId());
                reviewData.put("Form_id", formRef);
            }

            // Save to Firestore
            DocumentReference docRef;
            if (savedReview.getFirestoreId() != null && !savedReview.getFirestoreId().isEmpty()) {
                // Update existing document
                docRef = firestore.collection(COLLECTION_NAME).document(savedReview.getFirestoreId());
                docRef.set(reviewData).get();
            } else {
                // Create new document
                docRef = firestore.collection(COLLECTION_NAME).document();
                docRef.set(reviewData).get();

                // Update local entity with Firestore ID
                savedReview.setFirestoreId(docRef.getId());
                savedReview = dataManager.save(savedReview);
            }

            log.info("Review saved successfully with Firestore ID: {}", savedReview.getFirestoreId());
            return savedReview;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error saving review to Firestore", e);
            throw new RuntimeException("Failed to save review", e);
        }
    }

    /**
     * Load review from Firestore by ID
     */
    public Review loadFromFirestore(String firestoreId) {
        try {
            DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(firestoreId);
            DocumentSnapshot document = docRef.get().get();

            if (document.exists()) {
                Review review = dataManager.create(Review.class);
                review.setFirestoreId(document.getId());
                review.setComments(document.getString("comments"));
                review.setReviewStatus(document.getString("review_status"));

                Timestamp reviewedAt = document.getTimestamp("reviewed_at");
                if (reviewedAt != null) {
                    review.setReviewedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(reviewedAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                // Handle admin reference
                DocumentReference adminRef = (DocumentReference) document.get("Admin_id");
                if (adminRef != null) {
                    String adminFirestoreId = adminRef.getId();
                    List<Admin> admins = dataManager.load(Admin.class)
                            .query("select a from Admin a where a.firestoreId = :firestoreId")
                            .parameter("firestoreId", adminFirestoreId)
                            .list();
                    if (!admins.isEmpty()) {
                        review.setAdmin(admins.get(0));
                    }
                }

                // Handle form reference
                DocumentReference formRef = (DocumentReference) document.get("Form_id");
                if (formRef != null) {
                    String formFirestoreId = formRef.getId();
                    List<Form> forms = dataManager.load(Form.class)
                            .query("select f from Form f where f.firestoreId = :firestoreId")
                            .parameter("firestoreId", formFirestoreId)
                            .list();
                    if (!forms.isEmpty()) {
                        review.setForm(forms.get(0));
                    }
                }

                return dataManager.save(review);
            }
            return null;

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error loading review from Firestore", e);
            throw new RuntimeException("Failed to load review", e);
        }
    }

    /**
     * Sync all reviews from Firestore to local database
     */
    public List<Review> syncFromFirestore() {
        List<Review> reviews = new ArrayList<>();
        try {
            CollectionReference collection = firestore.collection(COLLECTION_NAME);
            QuerySnapshot querySnapshot = collection.get().get();

            for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                // Check if already exists locally
                List<Review> existing = dataManager.load(Review.class)
                        .query("select r from Review r where r.firestoreId = :firestoreId")
                        .parameter("firestoreId", document.getId())
                        .list();

                Review review;
                if (existing.isEmpty()) {
                    review = dataManager.create(Review.class);
                } else {
                    review = existing.get(0);
                }

                review.setFirestoreId(document.getId());
                review.setComments(document.getString("comments"));
                review.setReviewStatus(document.getString("review_status"));

                Timestamp reviewedAt = document.getTimestamp("reviewed_at");
                if (reviewedAt != null) {
                    review.setReviewedAt(LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(reviewedAt.getSeconds()),
                            ZoneId.systemDefault()));
                }

                // Handle admin reference
                DocumentReference adminRef = (DocumentReference) document.get("Admin_id");
                if (adminRef != null) {
                    String adminFirestoreId = adminRef.getId();
                    List<Admin> admins = dataManager.load(Admin.class)
                            .query("select a from Admin a where a.firestoreId = :firestoreId")
                            .parameter("firestoreId", adminFirestoreId)
                            .list();
                    if (!admins.isEmpty()) {
                        review.setAdmin(admins.get(0));
                    }
                }

                // Handle form reference
                DocumentReference formRef = (DocumentReference) document.get("Form_id");
                if (formRef != null) {
                    String formFirestoreId = formRef.getId();
                    List<Form> forms = dataManager.load(Form.class)
                            .query("select f from Form f where f.firestoreId = :firestoreId")
                            .parameter("firestoreId", formFirestoreId)
                            .list();
                    if (!forms.isEmpty()) {
                        review.setForm(forms.get(0));
                    }
                }

                reviews.add(dataManager.save(review));
            }

            log.info("Synced {} reviews from Firestore", reviews.size());

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error syncing reviews from Firestore", e);
            throw new RuntimeException("Failed to sync reviews", e);
        }

        return reviews;
    }

    /**
     * Delete review from both Firestore and local database
     */
    public void delete(Review review) {
        try {
            if (review.getFirestoreId() != null && !review.getFirestoreId().isEmpty()) {
                firestore.collection(COLLECTION_NAME).document(review.getFirestoreId()).delete().get();
            }
            dataManager.remove(review);
            log.info("Review deleted successfully");

        } catch (ExecutionException | InterruptedException e) {
            log.error("Error deleting review from Firestore", e);
            throw new RuntimeException("Failed to delete review", e);
        }
    }

    /**
     * Find reviews by form
     */
    public List<Review> findByForm(Form form) {
        return dataManager.load(Review.class)
                .query("select r from Review r where r.form = :form")
                .parameter("form", form)
                .list();
    }

    /**
     * Find reviews by admin
     */
    public List<Review> findByAdmin(Admin admin) {
        return dataManager.load(Review.class)
                .query("select r from Review r where r.admin = :admin")
                .parameter("admin", admin)
                .list();
    }
}

