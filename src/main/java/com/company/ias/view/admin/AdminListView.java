    package com.company.ias.view.admin;

import com.company.ias.entity.Admin;
import com.company.ias.service.AdminService;
import com.company.ias.view.main.MainView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Admin list view with Firebase integration
 * Note: This is a template view. To use it:
 * 1. Generate standard CRUD screens using Jmix Studio
 * 2. Add the syncFromFirestore button to the XML
 * 3. Inject AdminService and use it for save/delete operations
 */
@Route(value = "admins", layout = MainView.class)
@ViewController(id = "Admin.list")
@ViewDescriptor(path = "admin-list-view.xml")
@LookupComponent("adminsDataGrid")
@DialogMode(width = "64em")
public class AdminListView extends StandardListView<Admin> {

    @Autowired
    private AdminService adminService;

    @Autowired
    private Notifications notifications;

    /**
     * Sync admins from Firestore
     * Add a button with id="syncFromFirestoreBtn" to your XML view
     */
    @Subscribe("syncFromFirestoreBtn")
    public void onSyncFromFirestoreBtnClick(ClickEvent<JmixButton> event) {
        try {
            List<Admin> syncedAdmins = adminService.syncFromFirestore();

            // Reload data
            getViewData().loadAll();

            if (syncedAdmins.isEmpty()) {
                notifications.create("No admins found in Firestore to sync")
                        .withType(Notifications.Type.WARNING)
                        .show();
            } else {
                notifications.create(String.format("Successfully synced %d admin(s) from Firestore", syncedAdmins.size()))
                        .withType(Notifications.Type.SUCCESS)
                        .show();
            }

        } catch (Exception e) {
            String errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "Unknown error occurred";
            }

            // Check for specific error types
            if (errorMessage.contains("service-account.json")) {
                notifications.create("Firebase credentials not found. Please add service-account.json to resources folder.")
                        .withType(Notifications.Type.ERROR)
                        .show();
            } else if (errorMessage.contains("Bean Validation")) {
                notifications.create("Data validation error: Some required fields are missing in Firestore. Check logs for details.")
                        .withType(Notifications.Type.ERROR)
                        .show();
            } else if (errorMessage.contains("Firebase")) {
                notifications.create("Firebase connection error: " + errorMessage)
                        .withType(Notifications.Type.ERROR)
                        .show();
            } else {
                notifications.create("Error syncing: " + errorMessage)
                        .withType(Notifications.Type.ERROR)
                        .show();
            }
        }
    }

    /**
     * Example: Custom delete action that uses Firebase service
     * To use this, create a custom action in your XML view
     */
    public void deleteWithFirebase(Admin admin) {
        try {
            adminService.delete(admin);

            notifications.create("Admin deleted from Firestore and local database")
                    .withType(Notifications.Type.SUCCESS)
                    .show();

            getViewData().loadAll();

        } catch (Exception e) {
            notifications.create("Error deleting: " + e.getMessage())
                    .withType(Notifications.Type.ERROR)
                    .show();
        }
    }
}

