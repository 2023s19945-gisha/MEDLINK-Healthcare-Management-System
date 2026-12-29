# Setup guide

## 1. Restore the original Android Studio build files

The source supplied for this repository includes Java classes, resources and the Android manifest. It does not include Gradle build files. Copy the following from your original Android Studio project (use the actual extension and version from that project):

- Root `settings.gradle` or `settings.gradle.kts`
- Root `build.gradle` or `build.gradle.kts`
- `gradle.properties` (check for secrets first)
- `app/build.gradle` or `app/build.gradle.kts`
- `gradle/wrapper/gradle-wrapper.properties` and `gradle-wrapper.jar`
- `gradlew` and `gradlew.bat`
- `gradle/libs.versions.toml`, if the original uses a version catalog
- `app/proguard-rules.pro`, if referenced

Preserve the original SDK, Android Gradle Plugin, Gradle and dependency versions. The Java package name is `com.example.medlink`; restore the original namespace and application ID. The observed source uses AndroidX AppCompat, Activity Result APIs, CardView, Material Components, Firebase Auth and Firestore.

Do not copy build output, signing keys or private configuration into the repository. Do not change the Java package layout.

## 2. Configure an isolated Firebase test project

1. Set up a separate Firebase project for fictional demonstration users, not a live healthcare database.
2. Register your Android application using its actual application ID.
3. Place the resulting `google-services.json` in `app/` locally. The repository ignores this file.
4. Enable email/password authentication and configure Firestore.
5. Recover and review the original Firestore rules and indexes before deploying. They were not included in the export. Never use unrestricted test-mode rules with a public app.
6. Test intended role permissions and denial of unauthorized reads and writes across patient, doctor and pharmacy accounts.

## 3. Configure demo file uploads

In `app/src/main/java/com/example/medlink/CloudinaryUploader.java`, replace the example cloud name and unsigned upload preset with the settings of an isolated development account locally. Do not commit live settings. Never embed a Cloudinary API secret in an Android application.

The original uploader uses direct unsigned uploads, which are not appropriate for sensitive documents. Use only synthetic files for demo testing and restrict the upload preset. Before real-world deployment, redesign file uploads around authenticated access, server-side authorization and private delivery.

## 4. Open and test

After the original Gradle configuration is restored, open the repository root in Android Studio, sync Gradle, install the original required Android SDK, and run on a physical Android device or emulator.

Test each role with fictional accounts: registration, sign-in, appointment booking and approval, prescription creation and sharing, and bill/document uploads. Verify error handling and unauthorized-access rejection.

The build and connected services were not tested when preparing this source export.

## 5. Publish on GitHub

Extract the repository ZIP, open the named folder, and upload its contents using GitHub Desktop (recommended) or GitHub's web interface. Follow [the publication checklist](PUBLICATION_CHECKLIST.md) before making the repository public.
