package com.company.ias.view.admin;

import com.company.ias.entity.Admin;
import com.company.ias.service.AdminService;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.Notifications;
import io.jmix.flowui.view.*;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Admin detail view with Firebase integration
 */
@Route(value = "admins/:id", layout = com.company.ias.view.main.MainView.class)
@ViewController("Admin.detail")
@ViewDescriptor("admin-detail-view.xml")
@EditedEntityContainer("adminDc")
public class AdminDetailView extends StandardDetailView<Admin> {

    @Autowired
    private AdminService adminService;

    @Autowired
    private Notifications notifications;

    /**
     * Override to save to Firebase instead of using DataManager
     */
    @Subscribe
    public void onBeforeSave(BeforeSaveEvent event) {
        Admin admin = getEditedEntity();

        try {
            // Validate before saving
            if (!validateAdmin(admin)) {
                event.preventSave();
                return;
            }

            // Save to Firebase (which also saves to local DB)
            adminService.save(admin);

            notifications.create("Admin saved successfully to Firestore")
                    .withType(Notifications.Type.SUCCESS)
                    .show();

            event.preventSave(); // Prevent default save

        } catch (Exception e) {
            notifications.create("Error saving admin: " + e.getMessage())
                    .withType(Notifications.Type.ERROR)
                    .show();
            event.preventSave();
        }
    }

    /**
     * Validate admin data before saving
     */
    private boolean validateAdmin(Admin admin) {
        if (admin.getAdminName() == null || admin.getAdminName().trim().isEmpty()) {
            notifications.create("Admin name is required")
                    .withType(Notifications.Type.WARNING)
                    .show();
            return false;
        }

        if (admin.getEmail() == null || admin.getEmail().trim().isEmpty()) {
            notifications.create("Email is required")
                    .withType(Notifications.Type.WARNING)
                    .show();
            return false;
        }

        if (admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            notifications.create("Password is required")
                    .withType(Notifications.Type.WARNING)
                    .show();
            return false;
        }

        if (admin.getRole() == null || admin.getRole().trim().isEmpty()) {
            notifications.create("Role is required")
                    .withType(Notifications.Type.WARNING)
                    .show();
            return false;
        }

        // TODO: Add password strength validation
        // TODO: Hash password before saving

        return true;
    }

    @Subscribe
    public void onInitEntity(InitEntityEvent<Admin> event) {
        // Set default values for new admins
        Admin admin = event.getEntity();
        admin.setRole("USER"); // Default role
    }
}

