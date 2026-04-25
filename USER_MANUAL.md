# 📘 IQora User Manual

**Version:** 1.0  
**Platform:** Android  
**Last Updated:** March 2026

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [System Requirements](#2-system-requirements)
3. [Installation](#3-installation)
4. [Getting Started](#4-getting-started)
   - 4.1 [Splash Screen](#41-splash-screen)
   - 4.2 [Creating an Account (Sign Up)](#42-creating-an-account-sign-up)
   - 4.3 [Logging In](#43-logging-in)
5. [Dashboard (Main Menu)](#5-dashboard-main-menu)
   - 5.1 [Greeting & Hero Section](#51-greeting--hero-section)
   - 5.2 [Featured Tools Cards](#52-featured-tools-cards)
   - 5.3 [Floating AI Tutor (Inzagi)](#53-floating-ai-tutor-inzagi)
   - 5.4 [Navigation Drawer (Side Menu)](#54-navigation-drawer-side-menu)
   - 5.5 [Bottom Navigation Bar](#55-bottom-navigation-bar)
6. [AI-Powered Tools](#6-ai-powered-tools)
   - 6.1 [Topic Generator](#61-topic-generator)
   - 6.2 [Title Creator](#62-title-creator)
   - 6.3 [Chapter Generator](#63-chapter-generator)
   - 6.4 [RRL Summarizer](#64-rrl-summarizer)
   - 6.5 [Grammar & APA Checker](#65-grammar--apa-checker)
   - 6.6 [Plagiarism & Humanization Checker](#66-plagiarism--humanization-checker)
   - 6.7 [AI Chat with Inzagi](#67-ai-chat-with-inzagi)
   - 6.8 [Practice Defense](#68-practice-defense)
   - 6.9 [PDF / DOC Export](#69-pdf--doc-export)
7. [Group Collaboration](#7-group-collaboration)
   - 7.1 [Creating a Group](#71-creating-a-group)
   - 7.2 [Joining a Group](#72-joining-a-group)
   - 7.3 [Group Chat](#73-group-chat)
   - 7.4 [Shared Documents](#74-shared-documents)
   - 7.5 [Leaving a Group](#75-leaving-a-group)
8. [Saved Documents](#8-saved-documents)
   - 8.1 [Personal Documents](#81-personal-documents)
   - 8.2 [Group Documents](#82-group-documents)
   - 8.3 [Uploading Files](#83-uploading-files)
9. [Profile Management](#9-profile-management)
   - 9.1 [Viewing Your Profile](#91-viewing-your-profile)
   - 9.2 [Changing Your Avatar](#92-changing-your-avatar)
   - 9.3 [Editing Your Display Name](#93-editing-your-display-name)
   - 9.4 [Changing Your Password](#94-changing-your-password)
10. [Settings](#10-settings)
11. [About](#11-about)
12. [Notifications](#12-notifications)
13. [Voice Input & Text-to-Speech](#13-voice-input--text-to-speech)
14. [Troubleshooting & FAQ](#14-troubleshooting--faq)

---

## 1. Introduction

**IQora** is an AI-powered thesis writing assistant designed for students and researchers. It provides a comprehensive suite of tools to help you brainstorm topics, generate chapter drafts, check grammar and APA formatting, practice your thesis defense, collaborate with group mates, and much more — all powered by Google's Gemini AI.

### Key Features at a Glance

| Feature | Description |
|---------|-------------|
| 🧠 **AI Chat (Inzagi)** | Conversational AI thesis mentor |
| 📝 **Topic Generator** | Generate research topic ideas |
| ✏️ **Title Creator** | Create professional thesis titles |
| 📖 **Chapter Generator** | Draft Chapters 1, 2, and 3 |
| 📚 **RRL Summarizer** | Summarize related literature |
| 📘 **Grammar & APA Checker** | Fix grammar and APA 7th edition formatting |
| 🔍 **Plagiarism Checker** | Check originality and humanization |
| 🎓 **Practice Defense** | Simulate thesis defense with AI panel |
| 📄 **PDF / DOC Export** | Export your work to PDF or DOC format |
| 👥 **Group Collaboration** | Create/join groups, chat, share documents |
| 💾 **Cloud Sync** | Save documents to Firebase cloud |

---

## 2. System Requirements

| Requirement | Minimum |
|---|---|
| **Operating System** | Android 7.0 (API 24) or higher |
| **Internet** | Active internet connection required |
| **Storage** | 100 MB free space |
| **Permissions** | Microphone (for voice input), Storage (for PDF export) |

---

## 3. Installation

1. Download the **IQora** APK or install from your distribution source.
2. Open the installer and follow the on-screen prompts.
3. Grant the requested permissions when prompted.
4. Launch the app.

---

## 4. Getting Started

### 4.1 Splash Screen

When you launch IQora, a splash screen appears for approximately 2 seconds while the app initializes.

- If you are **already logged in**, you will be automatically redirected to the **Dashboard**.
- If you are **not logged in**, you will be taken to the **Login Screen**.

> 📸 *Screenshot: Splash Screen*
>
> ![Splash Screen](screenshots/splash_screen.png)

---

### 4.2 Creating an Account (Sign Up)

To use IQora, you need to create an account.

**Steps:**

1. On the Login screen, tap **"Sign Up"** or **"Create Account"**.
2. Fill in the required fields:
   - **Full Name** — Your display name
   - **Email Address** — A valid email
   - **Password** — Minimum 6 characters
   - **Confirm Password** — Must match the password
3. Use the **eye icon** 👁️ to toggle password visibility.
4. Tap the **"Register"** button.
5. A loading indicator will appear while your account is being created.
6. Upon success, you will be redirected to the **Login Screen** with your email pre-filled.

> 📸 *Screenshot: Sign Up Screen*
>
> ![Sign Up Screen](screenshots/signup_screen.png)

**Error Messages You May Encounter:**

| Error | Cause |
|-------|-------|
| "This email is already registered" | Email already in use |
| "Password should be at least 6 characters" | Password too short |
| "Please enter a valid email address" | Invalid email format |
| "Network error" | No internet connection |

---

### 4.3 Logging In

**Steps:**

1. Enter your **email address** and **password**.
2. Tap the **"Login"** button.
3. A loading dialog will appear showing **"Signing in..."** followed by **"Welcome back!"**
4. You will be redirected to the **Dashboard**.

> 📸 *Screenshot: Login Screen*
>
> ![Login Screen](screenshots/login_screen.png)

---

## 5. Dashboard (Main Menu)

The Dashboard is your central hub for accessing all IQora features.

> 📸 *Screenshot: Dashboard / Main Menu*
>
> ![Dashboard](screenshots/dashboard_main.png)

---

### 5.1 Greeting & Hero Section

At the top of the Dashboard, you'll see:

- **Personalized greeting**: "Hi, [Your Name] 👋"
- **Motivational subtitle**: "Let's craft your next thesis milestone today."
- **Your avatar**: Displayed beside your greeting
- **Weekly statistics**:
  - **AI Sessions this week** — Number of AI tools you've used this week
  - **Saved documents** — Total number of documents saved to your account

> 📸 *Screenshot: Hero / Greeting Section*
>
> ![Hero Section](screenshots/dashboard_hero.png)

---

### 5.2 Featured Tools Cards

Below the hero section, you'll find quick-access cards for the most popular tools:

- **Topic Generator** — Generate thesis topic ideas
- **Title Creator** — Create professional thesis titles
- **My Group** — Access your study group
- **More** — View all available tools

Tapping any card opens the corresponding feature with a brief loading animation.

> 📸 *Screenshot: Feature Cards Section*
>
> ![Feature Cards](screenshots/dashboard_cards.png)

---

### 5.3 Floating AI Tutor (Inzagi)

A small floating tutor icon appears at the bottom-right corner of the Dashboard. This is **Inzagi**, your AI thesis mentor.

**How it works:**

- **Tap the tutor icon** to toggle a tip bubble that displays rotating motivational quotes, thesis tips, and defense advice.
- The tip **rotates automatically every 60 seconds**.
- **Tap the bubble** to open a conversation with Inzagi (AI Chat).
- **Tap the ✕ close button** to dismiss the bubble.

> 📸 *Screenshot: Floating AI Tutor Bubble*
>
> ![AI Tutor Bubble](screenshots/floating_tutor.png)

**Sample Tips:**
- "Write 10 minutes a day — consistency beats perfection."
- "Practice your script 3–5 times."
- "Always back your claims with credible sources."

---

### 5.4 Navigation Drawer (Side Menu)

Swipe from the left edge or tap the **hamburger menu icon (☰)** on the toolbar to open the Navigation Drawer.

**Menu Items:**

| Menu Item | Action |
|-----------|--------|
| **Header** (name + avatar) | Opens your Profile |
| 👤 Profile | View and edit your profile |
| 👥 My Group | Manage your thesis group |
| ⚙️ Settings | App settings and preferences |
| 💾 Saved Documents | View your saved work |
| ℹ️ About | About the app |
| 🚪 Logout | Sign out of your account |

> 📸 *Screenshot: Navigation Drawer*
>
> ![Navigation Drawer](screenshots/nav_drawer.png)

---

### 5.5 Bottom Navigation Bar

The bottom of the screen has a navigation bar with three tabs:

| Tab | Icon | Action |
|-----|------|--------|
| **Home** | 🏠 | Returns to the Dashboard |
| **Chat** | 💬 | Opens Group Chat (if you're in a group) |
| **Profile** | 👤 | Opens your Profile |

> [!NOTE]
> If you tap **Chat** and you're not in any group, you'll be prompted to create or join one first.

> 📸 *Screenshot: Bottom Navigation Bar*
>
> ![Bottom Navigation](screenshots/bottom_nav.png)

---

## 6. AI-Powered Tools

Access all AI tools from the **Tools** screen by tapping the **"More"** card on the Dashboard, or by navigating through the sidebar.

> 📸 *Screenshot: All Tools Screen*
>
> ![Tools Screen](screenshots/tools_screen.png)

---

### 6.1 Topic Generator

Generate research-worthy thesis topics based on your keywords.

**How to Use:**

1. Open **Topic Generator** from the Dashboard or Tools screen.
2. Enter **keywords or a category** in the input field (e.g., "artificial intelligence in education").
3. Select the **research type**: **Qualitative** or **Quantitative**.
4. Tap **"Generate"**.
5. The AI will produce **5–7 thesis topics** with brief descriptions.
6. Use the **🔊 speaker button** to hear the results read aloud.
7. Tap **"Save Document"** to save the generated topics to your account.

> 📸 *Screenshot: Topic Generator — Input*
>
> ![Topic Generator Input](screenshots/topic_gen_input.png)

> 📸 *Screenshot: Topic Generator — Results*
>
> ![Topic Generator Results](screenshots/topic_gen_results.png)

**Features:**
- 🎤 Voice input for hands-free topic entry
- 🔊 Text-to-speech for listening to results
- 💾 Save results to your documents

---

### 6.2 Title Creator

Create professional, research-worthy thesis titles from keywords.

**How to Use:**

1. Open **Title Creator**.
2. Enter your **keywords or topic** (e.g., "social media mental health teenagers").
3. Tap **"Generate Titles"**.
4. The AI will generate **5–7 professional thesis titles**.
5. Save the results for later reference.

> 📸 *Screenshot: Title Creator — Input*
>
> ![Title Creator Input](screenshots/title_creator_input.png)

> 📸 *Screenshot: Title Creator — Results*
>
> ![Title Creator Results](screenshots/title_creator_results.png)

**Features:**
- 🎤 Voice input support
- 🔊 Text-to-speech playback
- 💾 Save to documents

---

### 6.3 Chapter Generator

Generate complete, detailed academic thesis chapters powered by AI.

**Supported Chapters:**

| Chapter | Content |
|---------|---------|
| **Chapter 1 — Introduction** | Background, Statement of the Problem, Objectives, Significance, Scope & Limitations, Definition of Terms |
| **Chapter 2 — Review of Related Literature** | Synthesis of Studies, Theoretical Framework, Conceptual Framework, Research Gap |
| **Chapter 3 — Research Methodology** | Research Design, Participants, Instruments, Data Gathering Procedure, Statistical Treatment |

**How to Use:**

1. Open **Chapter Generator**.
2. Enter your **thesis topic** in the text field.
3. Select the **chapter** from the dropdown (Chapter 1, 2, or 3).
4. Tap **"Generate Chapter"**.
5. Wait for the AI to produce the full chapter content.
6. View the result in the result card below.
7. Use the **🔊 Speak** button to have the chapter read aloud.
8. Tap **"Save Document"** to save the chapter.

> 📸 *Screenshot: Chapter Generator — Input*
>
> ![Chapter Generator Input](screenshots/chapter_gen_input.png)

> 📸 *Screenshot: Chapter Generator — Results*
>
> ![Chapter Generator Results](screenshots/chapter_gen_results.png)

**Features:**
- 🎤 Voice input for thesis topic
- 🔊 Text-to-speech for generated chapter
- 💾 Save generated chapter to documents
- 📖 Comprehensive, academic-quality content

---

### 6.4 RRL Summarizer

Summarize your Review of Related Literature (RRL) texts into concise, organized summaries.

**How to Use:**

1. Open **RRL Summarizer**.
2. Paste or type your **RRL text** in the input field.
3. Tap **"Generate Summary"**.
4. The AI will produce a structured summary covering:
   - Main themes and topics
   - Key findings
   - Research gaps
   - Important methodologies
   - Conclusions
5. Use the **📋 Copy** button to copy the result to your clipboard.
6. Tap **"Save Document"** to save the summary.

> 📸 *Screenshot: RRL Summarizer — Input*
>
> ![RRL Summarizer Input](screenshots/rrl_input.png)

> 📸 *Screenshot: RRL Summarizer — Results*
>
> ![RRL Summarizer Results](screenshots/rrl_results.png)

---

### 6.5 Grammar & APA Checker

Check and fix grammar errors and APA 7th Edition formatting in your academic writing.

**How to Use:**

1. Open **Grammar & APA Checker**.
2. Paste your **academic text** in the input field.
3. Tap **"Fix Grammar and APA"**.
4. The AI will provide:
   - **Corrected text** with all fixes applied
   - **Grammar corrections** with before/after examples
   - **APA formatting fixes** with rule references
   - **Style improvements** with explanations
   - **Clarity enhancements**
   - **Overall assessment**
5. Use the **📋 Copy** button to copy the corrected result.
6. Tap **"Save Document"** to save.

> 📸 *Screenshot: Grammar & APA Checker — Input*
>
> ![Grammar APA Input](screenshots/grammar_apa_input.png)

> 📸 *Screenshot: Grammar & APA Checker — Results*
>
> ![Grammar APA Results](screenshots/grammar_apa_results.png)

---

### 6.6 Plagiarism & Humanization Checker

Analyze your text for plagiarism risks and assess how human-like the writing sounds.

**How to Use:**

1. Open **Plagiarism & Humanization Checker**.
2. Paste the **text** you want to check.
3. Tap **"Check Plagiarism"**.
4. The AI will analyze and report:
   - **Originality Score** (0–100%)
   - **Human-Like Quality** (0–100%)
   - **Risk Level** (Low / Medium / High)
   - **Plagiarism Issues Found**
   - **Humanization Suggestions**
   - **Recommendations for Improvement**
5. Use **"Copy Text"** to copy your original text or **"Copy Feedback"** to copy the AI analysis.
6. Tap **"Save Document"** to save the report.

> 📸 *Screenshot: Plagiarism Checker — Input*
>
> ![Plagiarism Check Input](screenshots/plagiarism_input.png)

> 📸 *Screenshot: Plagiarism Checker — Results*
>
> ![Plagiarism Check Results](screenshots/plagiarism_results.png)

---

### 6.7 AI Chat with Inzagi

Have a free-form conversation with **Inzagi**, your AI thesis mentor. Ask anything about your thesis — from brainstorming to methodology questions.

**How to Use:**

1. Open **AI Chat** from the Dashboard, Tools screen, or by tapping the floating tutor bubble.
2. Type your message in the text field at the bottom.
3. Tap the **Send** button.
4. Inzagi will respond with structured, evidence-aware guidance.
5. The conversation maintains **context** of your recent messages for coherent multi-turn discussions.

> 📸 *Screenshot: AI Chat with Inzagi*
>
> ![AI Chat](screenshots/ai_chat.png)

**Features:**
- 🎤 **Voice input** — Tap the microphone icon to speak your message
- 🔊 **Listen to response** — Tap the speaker icon to hear Inzagi's latest response
- 💬 **Contextual conversation** — Inzagi remembers the last 10 messages for continuity
- 📊 **Status indicator** — Shows "Online • Ready to brainstorm" when connected

---

### 6.8 Practice Defense

Simulate a thesis defense experience with an AI panel member who asks challenging but fair questions about your thesis.

**How to Use:**

1. Open **Practice Defense**.
2. Enter your **thesis topic** in the input field.
3. Tap **"Start Practice"**.
4. The AI panel member will ask you **5 questions**, one at a time.
5. For each question:
   - Read or listen to the question (it's spoken aloud automatically).
   - Type your answer in the text field, or use **🎤 voice input**.
   - Tap the **Submit** button to send your answer.
   - The AI will evaluate your answer and provide:
     - **Score** (1–10)
     - **Feedback** — Overall assessment
     - **Strengths** — What was good
     - **Improvements** — What could be better
   - Optionally, tap **"Skip Question"** to move to the next.
6. After all 5 questions, a **Final Results** dialog appears showing:
   - Total questions answered
   - Average score
   - Performance percentage
   - Performance rating (Excellent / Very Good / Good effort / Keep practicing)
7. Choose **"New Session"** to practice again or **"Exit"** to leave.

> 📸 *Screenshot: Practice Defense — Topic Input*
>
> ![Practice Defense Input](screenshots/defense_input.png)

> 📸 *Screenshot: Practice Defense — Q&A Conversation*
>
> ![Practice Defense Conversation](screenshots/defense_conversation.png)

> 📸 *Screenshot: Practice Defense — Final Results*
>
> ![Practice Defense Results](screenshots/defense_results.png)

---

### 6.9 PDF / DOC Export

Export your thesis content as a **PDF** or **DOC** (RTF) file.

**How to Use:**

1. Open **Doc Tools** from the Tools screen.
2. Enter a **Document Title**.
3. Paste or type the **content** you want to export.
4. Select the **output format**:
   - **PDF** — Standard PDF format
   - **DOC** — RTF format compatible with Microsoft Word and Google Docs
5. Tap **"Export as PDF"** or **"Export as DOC"**.
6. The file is:
   - **Saved locally** to `Downloads/ThesisSense/` on your device
   - **Uploaded to the cloud** automatically for backup

> 📸 *Screenshot: PDF / DOC Export*
>
> ![PDF Export](screenshots/pdf_export.png)

---

## 7. Group Collaboration

IQora lets you collaborate with classmates or thesis group mates through groups.

> 📸 *Screenshot: Group Management*
>
> ![Group Management](screenshots/group_management.png)

---

### 7.1 Creating a Group

1. Open **My Group** from the Dashboard card, Navigation Drawer, or Tools screen.
2. In the **"Create a Group"** section, enter a **Group Name**.
3. Tap **"Create Group"**.
4. Your group is created, and a unique **6-digit join code** is generated.
5. Share this code with your group mates so they can join.

> 📸 *Screenshot: Create Group*
>
> ![Create Group](screenshots/group_create.png)

---

### 7.2 Joining a Group

1. Open **My Group**.
2. In the **"Join a Group"** section, enter the **6-digit join code** provided by your group member.
3. Tap **"Join Group"**.
4. You'll be added to the group and can see group details, members, and shared documents.

> 📸 *Screenshot: Join Group*
>
> ![Join Group](screenshots/group_join.png)

---

### 7.3 Group Chat

Once you're part of a group, you can communicate with your members in real-time.

**How to Access:**
- Tap the **Chat** tab in the bottom navigation bar.
- Or tap **"Open Chat"** from the Group Management screen.

**Features:**
- Real-time messaging powered by Firebase Firestore
- Messages display sender name and profile avatar
- Messages are ordered chronologically
- Auto-scrolls to the latest message

> 📸 *Screenshot: Group Chat*
>
> ![Group Chat](screenshots/group_chat.png)

---

### 7.4 Shared Documents

When you're in a group, shared documents appear in the Group Management screen under the **"Shared Thesis Documents"** section.

- Documents saved by any group member to the group collection appear here.
- View, open, or download shared files directly.

> 📸 *Screenshot: Shared Documents*
>
> ![Shared Documents](screenshots/shared_docs.png)

---

### 7.5 Leaving a Group

1. Open **My Group**.
2. Scroll down and tap **"Leave Group"**.
3. Confirm your choice in the dialog.
4. You will be removed from the group and returned to the "no group" state.

> [!WARNING]
> Leaving a group is permanent. You will lose access to the group's shared documents and chat history.

---

## 8. Saved Documents

Access all your saved thesis work in one place.

> 📸 *Screenshot: Saved Documents*
>
> ![Saved Documents](screenshots/saved_docs.png)

---

### 8.1 Personal Documents

- The **Personal** tab shows all documents you've personally saved.
- Documents include generated topics, titles, chapters, grammar checks, plagiarism reports, and more.
- Each document shows its title, type, and date.
- Documents are sorted by most recent first.

---

### 8.2 Group Documents

- The **Group** tab shows documents shared within your thesis group.
- Only available if you're part of a group.

> [!TIP]
> Switch between tabs by tapping **"Personal"** or **"Group"** at the top of the screen.

---

### 8.3 Uploading Files

- Tap the **floating action button (+)** at the bottom-right of the Saved Documents screen.
- Select a **PDF**, **DOC**, or **DOCX** file from your device.
- The file will be uploaded to Firebase cloud storage and appear in your documents list.

---

## 9. Profile Management

> 📸 *Screenshot: Profile Screen*
>
> ![Profile Screen](screenshots/profile_screen.png)

---

### 9.1 Viewing Your Profile

Your profile screen displays:

- **Profile avatar** — Your selected avatar or default icon
- **Display name** — Your registered name
- **Email address** — Your account email
- **Saved documents count** — Total number of saved documents
- **Last sync date** — Date and time of your most recent document save

---

### 9.2 Changing Your Avatar

IQora provides **12 pre-designed avatars** to choose from.

**How to Change:**

1. On the Profile screen, tap your **profile image** or tap **"Change Avatar"**.
2. A dialog appears with a grid of 12 avatar options.
3. Tap the avatar you want.
4. The avatar updates immediately across the app (profile, dashboard, navigation drawer, group chat).

> 📸 *Screenshot: Avatar Selection Dialog*
>
> ![Avatar Selection](screenshots/avatar_selection.png)

> [!TIP]
> Long-press your profile image to **remove** your current avatar and revert to the default icon.

---

### 9.3 Editing Your Display Name

1. On the Profile screen, tap **"Edit Profile"**.
2. A dialog appears with your current name.
3. Type your new display name.
4. Tap **"Save"**.
5. Your name updates on the profile and dashboard.

---

### 9.4 Changing Your Password

1. On the Profile screen, tap **"Change Password"**.
2. A **Verify Identity** dialog appears — enter your **current password**.
3. Tap **"Next"**.
4. After verification, a **Change Password** dialog appears:
   - Enter your **new password** (minimum 6 characters).
   - **Confirm** your new password.
5. Tap **"Update"**.

> [!IMPORTANT]
> You must verify your current password before changing to a new one for security purposes.

---

## 10. Settings

Configure app behavior and preferences.

> 📸 *Screenshot: Settings Screen*
>
> ![Settings Screen](screenshots/settings_screen.png)

| Setting | Description |
|---------|-------------|
| **Daily Thesis Tips** | Toggle daily motivational notifications on/off |
| **Detailed Answers** | Toggle between detailed or concise AI responses from Inzagi |
| **Voice Volume** | Adjust Inzagi's text-to-speech voice volume (slider) |
| **Theme / Workspace Style** | Choose between: Clean (default), High Contrast, or Dark Workspace |

---

## 11. About

The About screen provides information about the IQora app, including:

- App version
- Developer credits
- Purpose and mission

> 📸 *Screenshot: About Screen*
>
> ![About Screen](screenshots/about_screen.png)

---

## 12. Notifications

IQora includes two types of automated notifications:

| Notification | Schedule | Purpose |
|---|---|---|
| **Daily Thesis Tips** | 9:00 AM daily | Motivational tips and writing reminders |
| **Thesis Completion Reminder** | 6:00 PM daily | Reminder to continue thesis progress |

> [!TIP]
> You can enable or disable daily thesis tip notifications from the **Settings** screen.

---

## 13. Voice Input & Text-to-Speech

Many tools in IQora support **voice input** and **text-to-speech** for hands-free usage.

### Voice Input 🎤

- Look for the **microphone icon** (🎤) next to input fields.
- Tap it to start speaking.
- Your speech will be converted to text and inserted into the input field.
- **Required permission:** Microphone access.

**Supported in:**
- Topic Generator
- Title Creator
- Chapter Generator
- AI Chat
- Practice Defense (both topic and answer fields)

### Text-to-Speech 🔊

- Look for the **speaker icon** (🔊) after generating results.
- Tap it to hear the AI-generated content read aloud.
- The app uses your device's default text-to-speech engine and language.

**Supported in:**
- Topic Generator
- Title Creator
- Chapter Generator
- AI Chat (latest response)
- Practice Defense (questions are read aloud automatically)

---

## 14. Troubleshooting & FAQ

### Frequently Asked Questions

**Q: Why am I getting "API Key not configured" errors?**  
A: This is a developer-side configuration. Ensure the Gemini API key is properly set up.  If you're an end user, contact the app administrator.

**Q: Can I use IQora offline?**  
A: No. IQora requires an active internet connection to access AI features and sync documents with Firebase.

**Q: Where are my exported PDFs saved?**  
A: Exported files are saved to `Downloads/ThesisSense/` on your device and also uploaded to cloud storage.

**Q: How do I share my group's join code?**  
A: Tap the join code displayed on the Group Management screen — it will be **copied to your clipboard** automatically. Then paste and share it with your group mates.

**Q: Can I be in multiple groups?**  
A: No. You can only be in **one group at a time**. Leave your current group before joining another.

**Q: Is the AI-generated content plagiarism-free?**  
A: AI-generated content should be used as a **reference and starting point**, not submitted directly. Always review, revise, and properly cite sources in your final thesis.

**Q: How do I delete a saved document?**  
A: Swipe or long-press on a document card in the Saved Documents screen to delete it.

---

### Common Issues

| Issue | Solution |
|-------|----------|
| App crashes on launch | Update to the latest version; clear app cache |
| Login fails | Check email/password; verify internet connection |
| AI features not responding | Check internet; the AI service may be temporarily unavailable |
| Voice input not working | Ensure microphone permission is granted in device settings |
| PDF export fails | Ensure storage permission is granted; check available storage |
| Group chat not loading | Verify you are part of a group; check internet connection |

---

## 📎 Screenshot Reference Guide

Below is a checklist of all screenshots to be manually added to the `screenshots/` folder:

| # | Filename | Screen |
|---|----------|--------|
| 1 | `splash_screen.png` | Splash Screen |
| 2 | `signup_screen.png` | Sign Up Screen |
| 3 | `login_screen.png` | Login Screen |
| 4 | `dashboard_main.png` | Dashboard / Main Menu |
| 5 | `dashboard_hero.png` | Hero / Greeting Section |
| 6 | `dashboard_cards.png` | Feature Cards Section |
| 7 | `floating_tutor.png` | Floating AI Tutor Bubble |
| 8 | `nav_drawer.png` | Navigation Drawer (Side Menu) |
| 9 | `bottom_nav.png` | Bottom Navigation Bar |
| 10 | `tools_screen.png` | All Tools Screen |
| 11 | `topic_gen_input.png` | Topic Generator — Input |
| 12 | `topic_gen_results.png` | Topic Generator — Results |
| 13 | `title_creator_input.png` | Title Creator — Input |
| 14 | `title_creator_results.png` | Title Creator — Results |
| 15 | `chapter_gen_input.png` | Chapter Generator — Input |
| 16 | `chapter_gen_results.png` | Chapter Generator — Results |
| 17 | `rrl_input.png` | RRL Summarizer — Input |
| 18 | `rrl_results.png` | RRL Summarizer — Results |
| 19 | `grammar_apa_input.png` | Grammar & APA Checker — Input |
| 20 | `grammar_apa_results.png` | Grammar & APA Checker — Results |
| 21 | `plagiarism_input.png` | Plagiarism Checker — Input |
| 22 | `plagiarism_results.png` | Plagiarism Checker — Results |
| 23 | `ai_chat.png` | AI Chat with Inzagi |
| 24 | `defense_input.png` | Practice Defense — Topic Input |
| 25 | `defense_conversation.png` | Practice Defense — Q&A Conversation |
| 26 | `defense_results.png` | Practice Defense — Final Results |
| 27 | `pdf_export.png` | PDF / DOC Export |
| 28 | `group_management.png` | Group Management |
| 29 | `group_create.png` | Create Group |
| 30 | `group_join.png` | Join Group |
| 31 | `group_chat.png` | Group Chat |
| 32 | `shared_docs.png` | Shared Documents |
| 33 | `saved_docs.png` | Saved Documents |
| 34 | `profile_screen.png` | Profile Screen |
| 35 | `avatar_selection.png` | Avatar Selection Dialog |
| 36 | `settings_screen.png` | Settings Screen |
| 37 | `about_screen.png` | About Screen |

> [!IMPORTANT]
> Create a `screenshots/` folder in the same directory as this manual and add the screenshots listed above. Each screenshot should be a clear capture of the corresponding app screen.

---

*© 2026 IQora — Your AI-Powered Thesis Companion*
