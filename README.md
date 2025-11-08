# IAS - Immigration Application System

Jmix-based application with Firebase Firestore integration for managing immigration applications, forms, and reviews.

## 🌟 Features

- **Firebase Firestore Integration** - Cloud-based primary data storage
- **Dual Storage Architecture** - Local HSQLDB for caching and offline support
- **Admin Management** - User administration with role-based access
- **Applicant Management** - Track applicants and their information
- **Form Management** - Create and manage immigration forms
- **Review System** - Admin review workflow for submitted forms
- **Data Synchronization** - Bi-directional sync between Firestore and local DB

## 🏗️ Architecture

This application uses a dual storage architecture:
- **Firestore** (Firebase) - Primary cloud database
- **HSQLDB** - Local database for caching and offline operations

All CRUD operations automatically sync between both databases.

## 📋 Prerequisites

- Java 17 or higher
- Gradle 7.x or higher
- Firebase account with Firestore enabled
- Jmix Studio (recommended for UI development)

## 🚀 Quick Start

### 1. Clone and Setup

```bash
git clone <repository-url>
cd USA
```

### 2. Add Firebase Credentials

1. Download your Firebase service account JSON from [Firebase Console](https://console.firebase.google.com/)
2. Save it as `src/main/resources/service-account.json`
3. **Important**: This file is in .gitignore and should never be committed!

### 3. Build the Project

```bash
./gradlew build
```

Or on Windows:
```bash
gradlew.bat build
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will be available at: http://localhost:8080

Default credentials:
- Username: `admin`
- Password: `admin`

## 📚 Documentation

- **[SETUP_GUIDE.md](SETUP_GUIDE.md)** - Quick setup instructions
- **[FIREBASE_INTEGRATION.md](FIREBASE_INTEGRATION.md)** - Detailed Firebase integration guide
- **[IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md)** - Complete implementation overview

## 🗄️ Database Schema

### Collections in Firestore

1. **Admins** - System administrators
   - admin_name, email, password, role

2. **Applicants** - Immigration applicants
   - Fname, Lname, email, password, Birth_date, nationality

3. **Forms** - Immigration application forms
   - form_name, description, content, form_data, status, version
   - References: Applicant_id

4. **Review** - Form reviews by admins
   - Admin_id, Form_id, comments, review_status, reviewed_at

## 🎯 Key Components

### Entity Classes
- `Admin.java` - Admin entity
- `Applicant.java` - Applicant entity
- `Form.java` - Form entity
- `Review.java` - Review entity

### Service Layer
- `AdminService.java` - Admin CRUD + Firestore sync
- `ApplicantService.java` - Applicant CRUD + Firestore sync
- `FormService.java` - Form CRUD + Firestore sync
- `ReviewService.java` - Review CRUD + Firestore sync
- `FirestoreSyncService.java` - Orchestrates full sync

### Configuration
- `FirebaseConfig.java` - Firebase initialization

## 💡 Usage Examples

### Saving an Entity

```java
@Autowired
private AdminService adminService;

Admin admin = dataManager.create(Admin.class);
admin.setAdminName("John Doe");
admin.setEmail("john@example.com");
admin.setPassword("password123");
admin.setRole("ADMIN");

// Saves to both Firestore and local DB
adminService.save(admin);
```

### Syncing from Firestore

```java
@Autowired
private FirestoreSyncService syncService;

// Sync all collections
syncService.syncAll();

// Or sync specific collections
syncService.syncAdmins();
```

### Integrating in Jmix Views

```java
@Subscribe("syncBtn")
public void onSyncBtnClick(ClickEvent<JmixButton> event) {
    adminService.syncFromFirestore();
    getViewData().loadAll();
    notifications.create("Synced successfully!").show();
}
```

## 🛠️ Development

### Generate CRUD Screens

Using Jmix Studio:
1. Right-click on entity class
2. Select "New → Screen"
3. Choose "Entity list and detail screens"
4. Follow the wizard

### Integrate Firebase Services

Modify the generated controllers:
- Override `onBeforeSave` to use service.save()
- Override `onBeforeDelete` to use service.delete()
- Add sync buttons for Firestore synchronization

See `AdminListView.java` and `AdminDetailView.java` for examples.

## 🔒 Security

### Important Security Notes

1. **Never commit** `service-account.json` to version control
2. **Implement password hashing** using BCrypt (TODO)
3. **Configure Firebase Security Rules** in Firebase Console
4. **Add input validation** in service layer
5. **Implement proper authentication** before allowing operations

### Firebase Security Rules Example

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /Admins/{adminId} {
      allow read, write: if request.auth != null;
    }
    match /Applicants/{applicantId} {
      allow read, write: if request.auth != null;
    }
    match /Forms/{formId} {
      allow read, write: if request.auth != null;
    }
    match /Review/{reviewId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## 📦 Dependencies

Key dependencies added:
- `com.google.firebase:firebase-admin:9.2.0` - Firebase Admin SDK
- Standard Jmix dependencies for UI, data, and security

See `build.gradle` for complete dependency list.

## 🧪 Testing

```bash
./gradlew test
```

## 📊 Project Structure

```
USA/
├── src/main/java/com/company/ias/
│   ├── config/              # Firebase configuration
│   ├── entity/              # JPA entities
│   ├── service/             # Business logic + Firestore
│   ├── view/                # UI controllers
│   └── IASApplication.java  # Main application class
├── src/main/resources/
│   ├── application.properties
│   ├── service-account.json.example
│   └── com/company/ias/
│       ├── liquibase/       # Database migrations
│       └── view/            # UI descriptors (XML)
├── build.gradle
├── SETUP_GUIDE.md
├── FIREBASE_INTEGRATION.md
└── IMPLEMENTATION_SUMMARY.md
```

## 🐛 Troubleshooting

### Firebase initialization failed
- Verify `service-account.json` exists in `src/main/resources/`
- Check JSON file is valid (not corrupted)
- Ensure Firebase project is active

### Dependencies not found
- Run `./gradlew clean build --refresh-dependencies`
- Check internet connection
- Verify Gradle version compatibility

### Data not syncing
- Check application logs for errors
- Verify Firestore indexes are created
- Ensure entities have valid `firestoreId` values

## 📝 TODO

- [ ] Implement password hashing with BCrypt
- [ ] Add comprehensive input validation
- [ ] Create Jmix screens for all entities
- [ ] Implement proper error handling UI
- [ ] Add batch operations for better performance
- [ ] Configure Firebase Security Rules
- [ ] Add unit and integration tests
- [ ] Implement audit logging
- [ ] Add rate limiting for sync operations
- [ ] Create production deployment guide

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

[Add your license here]

## 👥 Authors

[Add authors here]

## 🙏 Acknowledgments

- Jmix Framework - https://www.jmix.io/
- Firebase - https://firebase.google.com/
- Vaadin Flow - https://vaadin.com/

---

For detailed setup and integration instructions, see the documentation files in this repository.

