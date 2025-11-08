Super-detailed walkthrough — clean new project and recovery steps

Purpose
This walkthrough shows how to create a clean Jmix + Vaadin (Flow) + Spring Boot project (Gradle) matching the structure and runtime behavior of your repository, and how to recover if things get messy. It also documents precise debugging steps for the specific errors you encountered: duplicate Vaadin routes, missing view registrations, missing @Subscribe targets, and Bean Validation prePersist failures.

Audience
Developers working on the project at D:\Projects\Let's hope it works\USA who need a reproducible recovery plan.

Prerequisites (exact)
- Java 17 JDK (Adoptium Temurin recommended)
  - On Windows (cmd.exe): install JDK 17, then set system environment variables (run as Administrator):

```bat
setx JAVA_HOME "C:\Program Files\Java\jdk-17" /M
setx PATH "%JAVA_HOME%\bin;%PATH%" /M
```

- Node.js 18+ (for Vaadin frontend builds). Add to PATH during installation.
- Git installed and configured: git config --global user.name "Your Name"; git config --global user.email "you@example.com"
- Gradle wrapper will be used from the project root (`gradlew.bat`).
- IDE: IntelliJ IDEA (Community or Ultimate). Jmix Studio plugin optional but useful.

Quick checklist before starting
- Verify `java -version` shows Java 17.
- Verify `node -v` and `npm -v` are present.
- From project root, use the included Gradle wrapper (`.\gradlew.bat`).

1) Create a brand-new project (recommended recovery path)
Option A — Use Jmix Studio / Jmix start wizard (recommended if using Jmix):
- Open Jmix Studio or the Jmix project generator and select a new project with:
  - Base package: com.company.ias
  - Build tool: Gradle
  - Java: 17
  - Vaadin Flow UI module enabled (FlowUI)
  - Spring Boot (3.x)
- Let the generator create the project and open it in IntelliJ.

Option B — Minimal manual skeleton (CLI)
1. Create a new folder and initialize Git:

```bat
mkdir "D:\Projects\IAS-clean"
cd "D:\Projects\IAS-clean"
git init
```

2. Create basic Gradle files or copy the existing wrapper from your repo. If you want to reuse the current repo's gradle wrapper, copy `gradlew`, `gradlew.bat`, and `gradle/wrapper/*` into the new folder.

3. Add `settings.gradle` and `build.gradle` with Java 17 toolchain and dependencies for Spring Boot, Vaadin 24.7.x and Jmix (or minimal Jmix placeholders). Use H2 for in-memory testing.

2) Important conventions to prevent the reported errors
This section covers the exact fixes for the errors you saw.

A — Avoid AmbiguousRouteConfigurationException (duplicate Vaadin routes)
Symptom: Exception on startup complaining two navigation targets have the same route.

Root causes:
- Two or more views annotated with the same `@Route("...")` string.
- `@RoutePrefix` and `@RouteAlias` combine to result in identical paths.

Fix & prevention:
- Always give each view a unique route value. If you have `AdminListView` and a second variation, use `@Route("admin-list")` and `@Route("admin-list-2")`.
- Search all views before adding a route:

```bat
findstr /S /I "@Route(" src\main\java\*.java
```

- If using Jmix menu/view registration, ensure IDs and `view` class names are unique and match the actual view classes.

B — NoSuchViewException: View 'Admin.list.2' is not defined
Symptom: Menu config references a view id that isn't registered in the view registry.

Root causes:
- Menu XML or menu provider references an invalid `view` id or class.
- Renamed or removed view but menu not updated.

Fix & prevention:
- Search for `Admin.list.2` in resources and code to find the offending menu entry:

```bat
findstr /S /I "Admin.list.2" *.*
```

- Update the menu xml (e.g. `src/main/resources/menu.xml` or Jmix menu config) to reference the actual view id or class. Prefer using fully-qualified view class names if available: `com.company.ias.view.admin.AdminListView`.
- After editing menu configs, restart the app to ensure ViewRegistry loads correctly.

C — Missing @Subscribe target (syncFromFirestoreBtn)
Symptom: DevelopmentException complaining about missing @Subscribe target in `AdminListView`.

Root causes:
- `@Subscribe("syncFromFirestoreBtn")` annotated method exists but no component with that id (`syncFromFirestoreBtn`) is declared in the view XML or code.
- Method signature doesn't match expected event type.

Fix & prevention:
- Ensure the component exists in the same view and has the exact id. If the view uses XML (Flow UI XML), ensure the component has `id="syncFromFirestoreBtn"`.
- Correct example method signature for Jmix FlowUI button click:

```java
@Subscribe("syncFromFirestoreBtn")
public void onSyncFromFirestoreBtnClick(Button.ClickEvent event) {
    // handle click
}
```

- Alternatively avoid Jmix autowiring for critical components: create `Button syncFromFirestoreBtn = new Button("Sync")` in the view constructor and call `syncFromFirestoreBtn.addClickListener(...)` directly.

D — Bean Validation prePersist violations (Admin entity)
Symptom: ConstraintViolationException during entity persist (prePersist) because required fields are null or invalid.

Root causes:
- Entity has `@NotNull`, `@Email`, or other validation annotations, and code tries to persist without setting them.
- `@PrePersist` lifecycle method does not set required defaults.

Fix & prevention:
- Inspect `Admin` entity for validation annotations. Decide which fields truly must be non-null.
- Use `@PrePersist` in the entity to set default values for non-nullable fields that can be generated automatically (e.g., `createdAt`, `id` if not generated by the DB).
- Example `@PrePersist`:

```java
@PrePersist
public void prePersist() {
    if (this.createdAt == null) {
        this.createdAt = Instant.now();
    }
}
```

- If a field must be provided by the UI (e.g. `username`), ensure the UI validates and sets the field prior to saving.
- To debug which fields failed validation, log the ConstraintViolationException details or run the failing operation in a small unit test against an in-memory H2 DB.

3) Build / Run commands (Windows, cmd.exe)

- Clean and build (skip tests to speed up dev):

```bat
.\gradlew.bat clean build -x test
```

- Run the application:

```bat
.\gradlew.bat bootRun
```

- Vaadin frontend build (if needed):

```bat
npm install
.\gradlew.bat vaadinBuildFrontend
```

4) Safe recovery plan if the repo is irreparably messy

Option A — revert to a known good Git commit:

```bat
git log --oneline
git reset --hard <good-commit-hash>
.\gradlew.bat clean build
```

Option B — create a new clean project and migrate incrementally
- Generate a new Jmix/Flow project (via Jmix Studio or CLI).
- Copy over entities first, then run and validate persisted entity lifecycle and Bean Validation.
- Next copy views one at a time, run the app and access each view URL to confirm no route duplication and menu items are valid.
- Finally copy menu/resources and other modules.

Option C — canonical minimal repro
- If you need to reproduce the current issue to debug, create a minimal project that only contains:
  - `Admin` entity
  - `AdminListView` (single view with a route)
  - `menu.xml` referencing that view
  - Build/run — reproduce the error more quickly and fix.

5) Debugging steps to diagnose the errors you posted

- Duplicate routes: search `@Route`, `@RouteAlias`, and `@RoutePrefix` across `src/main/java` and ensure all route strings are unique.
- NoSuchViewException: Search for the exact view id in all `src/main/resources` (menu xml, flow ui xml). Update references.
- @Subscribe missing: Search for `@Subscribe("` occurrences and verify every target id exists.
- Bean Validation prePersist: Run the failing save inside a small test using H2 and print the ConstraintViolationException.getConstraintViolations() to see field names and violations.

Example of checking violations in a quick test:

```java
try {
    entityManager.persist(admin);
    entityManager.flush();
} catch (ConstraintViolationException ex) {
    ex.getConstraintViolations().forEach(v -> System.err.println(v.getPropertyPath() + ": " + v.getMessage()));
    throw ex;
}
```

6) Preventative engineering habits
- Run the app frequently while adding features. Small, frequent runs catch configuration errors earlier.
- When adding views, do a repository-wide search for routes/id collisions before commit.
- Keep menu configs conservative: add menu items only after view exists and testable.
- Prefer explicit wiring for critical UI components rather than relying on wiring by id if you're frequently renaming things.

7) Useful search commands on Windows (cmd.exe)

- Find all @Route occurrences:

```bat
findstr /S /I "@Route(" src\main\java\*.java
```

- Find a specific id or menu entry:

```bat
findstr /S /I "Admin.list.2" src\*
```

- List menu xml files:

```bat
dir /S /B src\main\resources\*menu*.xml
```

8) Final notes
- This walkthrough is a conservative, reproducible recovery plan. If you use Jmix features intensively, prefer Jmix Studio to generate valid menu/view wiring. If you prefer complete control or Jmix compatibility is uncertain, implement views using plain Vaadin wiring (constructor wiring) which avoids Jmix `@Subscribe` autowiring pitfalls.

If you want, I can also place a tiny sample `Admin` entity and `AdminListView` files into a new branch to act as a minimal working example; say the word and I'll create them.
