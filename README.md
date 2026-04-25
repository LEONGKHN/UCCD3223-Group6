# Health Tracker Mobile Application

## Project Overview

Health Tracker is a mobile application designed to help users manage and improve their daily health and fitness habits. The application provides features such as user authentication, profile management, workout guidance, progress tracking, history records, reminders, notifications, and AI-assisted health support. The main purpose of this application is to encourage users to maintain a healthier lifestyle through a simple, organised, and user-friendly mobile platform.

This project was developed as a group mobile application project. Each member was assigned to specific modules and source code sections to ensure that the development work was clearly divided and properly documented. GitHub was used as the version control platform to store, manage, and track the project source code.

---

The source code of the mobile application Health Tracker was merged and pushed into GitHub using one of the group members' GitHub accounts.
While the repository was pushed to GitHub by a single account, the work on the source code was shared by all team members. 
The team members were allocated different parts of the application development, including user interface, user login and registration, database management, health tracking, testing and documentation. 
The GitHub repository was the final source code version control and back-up repository.

---

## Detailed Contribution Breakdown

### Member 1: User Authentication & Profile Management (LEONG KAH HAN)

Member 1 focused on the entry point of the Health Tracker application and user data management. The work involved developing the login and registration functions, managing user authentication using Firebase or local authentication, handling user preferences, and allowing users to edit their profile information. This member also contributed to the settings function and logout logic to ensure that users can manage their account properly.

**Activities contributed:**

- `LoginActivity`
- `RegisterActivity`
- `ProfileActivity`
- `SettingsActivity`

**Resources contributed:**

- `activity_login.xml`
- `activity_register.xml`
- `dialog_edit_profile.xml`

---

### Member 2: Workout Core & UI Components (KOH CHEN HEI)

Member 2 focused on the main fitness-related content of the application. The work involved designing and developing the workout list, workout detail page, workout categories, and main dashboard. This member also contributed to the main navigation hub of the application, allowing users to move between different features more easily.

**Activities contributed:**

- `WorkoutActivity`
- `WorkoutDetailActivity`
- `MainActivity`

**Models and adapters contributed:**

- `Workout.java`
- Workout list adapters

**Resources contributed:**

- `activity_workout.xml`
- `item_workout_card.xml`

---

### Member 3: Progress Tracking, Database & Notifications (TANG CHEN YIP)

Member 3 focused on progress tracking, local database management, history records, and user reminders. The work involved creating and managing the SQLite database using helper classes, storing user activity records, displaying progress using MPAndroidChart, and setting up reminders and notifications to encourage user engagement.

**Activities contributed:**

- `ProgressActivity`
- `HistoryActivity`

**Database and helper classes contributed:**

- `DatabaseHelper.java`
- `UserDatabaseHelper.java`
- `HabitLog.java`

**Notification-related files contributed:**

- `ReminderReceiver`
- `NotificationHelper`

**Resources contributed:**

- `activity_progress.xml`
- `activity_history.xml`
- `item_history.xml`

---

### Member 4: AI Integration & Network Services (LAW JIA WEI)

Member 4 focused on AI integration and external network services. The work involved developing the AI chat feature using WebView, setting up Retrofit for API communication, managing API service classes, and handling global network configuration. This module allows the application to provide health tips, external data, or AI-assisted health guidance to users.

**Activities contributed:**

- `AIChatActivity`

**Network files contributed:**

- `ApiService.java`
- `RetrofitClient.java`
- `TipResponse.java`

**Resources contributed:**

- `activity_ai_chat.xml`

---



