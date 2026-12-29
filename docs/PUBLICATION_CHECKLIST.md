# Before making the GitHub repository public

- [ ] Restore original Gradle files and confirm the project builds.
- [ ] Verify that sharing this academic project is permitted by the university and any collaborators.
- [ ] Review Java and XML for personal data, credentials and hardcoded service configuration.
- [ ] Keep Firebase configuration, signing keys and private settings out of the repository.
- [ ] Replace or disable the original unsigned Cloudinary upload preset if it may have been exposed.
- [ ] Test Firestore rules using separate demo accounts and deny unauthorized data access.
- [ ] Replace real names, contact information, medical details and account IDs in screenshots with fictional demo data.
- [ ] Review any presentation and APK before publishing separately.
- [ ] Confirm license choice and ownership.

## Packaging notes

All supplied Java classes, application resources and manifest were carried into the conventional Android source structure. The two project-specific Cloudinary values were replaced by placeholders. The debug APK, source-code screenshots, other interface screenshots and original presentation PDF were omitted because they may expose configuration or personal information. Only the blank patient-registration screen was included as a portfolio preview.

No Gradle files or Firestore rules were invented. No build, runtime or comprehensive security audit was performed.
