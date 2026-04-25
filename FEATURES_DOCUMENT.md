# IQora - Thesis Sense App Features & Source Code Documentation

This document provides a comprehensive overview of the **IQora** Android application, its main features, and the corresponding Kotlin source code files driving each functionality.

## 1. Authentication & Profile Management
The application uses **Firebase Authentication** and **Firestore** to manage user accounts, sessions, and profile personalization securely. 

* **`LoginActivity.kt`**: Handles user login, authentication state configuration, and transition into the app dashboard.
* **`SignUpActivity.kt`**: Handles new user registration, securely saving credentials via Firebase.
* **`SplashActivity.kt`**: The initial launch screen bridging the startup to either authentication or the main dashboard.
* **`ProfileActivity.kt`**: Displays user stats, sync data, allows changing passwords, editing user names, and changing the profile picture/avatar. Includes secure sign-out confirmation logic.
* **`EditProfileActivity.kt`**: Supplemental file for updating quick user profile details and settings.

## 2. Core Dashboard & Navigation
The central hub for the user, providing a jumping-off point to all the AI-based toolings.

* **`MainMenuActivity.kt`**: The primary dashboard featuring dynamic motivational quotes, floating AI tutor toggle, user statistic previews, and quick navigation grids. Contains a Navigation Drawer and Bottom Navigation logic.
* **`ToolsActivity.kt`**: A grid layout activity containing quick access to all available thesis and AI-powered tools within the system.

## 3. Core AI Thesis Generation Tools
These tools interface dynamically with AI (such as Gemini prompts) to generate and structure academic writing.

* **`TopicGeneratorActivity.kt`**: Generates relevant, trending, or specific research topics based on variables like academic field and interests.
* **`TitleCreatorActivity.kt`**: Acts on concepts to craft polished, professional, and academically sound research titles.
* **`ChapterGeneratorActivity.kt`**: Helps researchers formulate long-form chapter drafts interactively by expanding on given thesis parameters.
* **`RRLSummaryActivity.kt`**: Given research literature content or abstracts, condenses the knowledge into insight-packed summaries and Review of Related Literature entries.

## 4. Assessment & Refinement Tools
These features help polish existing content, ensuring it is ready for review and adheres to strict academic policies.

* **`PlagiarismCheckActivity.kt`**: Allows the user to assess the originality of their written drafts, detecting patterns and giving tips for rewriting.
* **`GrammarAPAActivity.kt`**: Polishes sentences for correct academic tone, grammar fixups, and strict APA citation formatting requirements.

## 5. Mentorship & Exam Preparation
Engaging, interactive modules that act as a personal academic mentor.

* **`AIChatActivity.kt`**: Interfaces with the "Inzagi AI" mentor. This acts as an omnipresent conversational chat entity answering academic flow questions.
* **`PracticeDefenseActivity.kt`**: Simulates thesis defense panel questions where researchers can type or voice prompt their responses, getting immediate panel-like feedback to bolster their confidence.

## 6. Real-Time Collaboration & Networking
Features designed for group thesis studies where communication and shared milestones are crucial.

* **`GroupManagementActivity.kt`**: Users can create group IDs, search for specific teams, and manage invitations/membership to a specific thesis group.
* **`GroupChatActivity.kt`**: A robust group chat screen enabling group members to communicate, share insights, and discuss tasks using Firebase Realtime/Firestore updates.
* **`service/GroupService.kt`**: The backend logic handling group interactions.

## 7. Storage, Saving & Exporting
Features centered around ensuring documents are preserved and accessible in hardcopy formats.

* **`SavedDocumentsActivity.kt`**: Interface displaying a user's locally or cloud-saved thesis documents, allowing viewing and editing workflows.
* **`PDFExportActivity.kt`**: Doc Tool functionality that binds the structured thesis chapters over to a well-formatted `.pdf` document for printing or turning in.
* **`util/DocumentHelper.kt`** & **`FirestoreHelper.kt`**: Backbone architecture managing data upload, parse, caching, and database retrieval. 

## 8. Reminders & Schedulers
Ensures the student consistently works toward their thesis deadlines.

* **`notifications/NotificationScheduler.kt`**: Configures periodic reminders via local Android AlarmManagers. 
* **`ThesisCompletionScheduler.kt`**: specifically manages completion-based and daily productivity motivation pushes at specific times (e.g., 6 PM reminders). Include specific `NotificationReceiver` and `NotificationUtils` classes.

---
*Created dynamically for the IQora Thesis Sense project setup.*
