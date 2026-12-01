# Skill Sharing - A Firebase-Based Learning Community App

<br>
<p align="center">
  <img src="docs/images/skill-sharing-logo.png" alt="Skill Sharing logo" width="18%">
</p>

<p align="center">
  <strong>Share what you know, discover practical skills, and learn together.</strong>
</p>

## Objective

The objective of **Skill Sharing** is to provide a simple, secure Android platform where users can share practical skills with a cover image, skill title, category, skill level, and short description. Users can explore skills from the community, search by title or category, and manage only the skills they created.

## Introduction

Skill Sharing is a Kotlin Android application developed in Android Studio with Firebase Authentication and Cloud Firestore. The project follows a focused learning-community workflow: users create an account, sign in, browse shared skills, search the feed, publish a skill with one cover image, and edit or remove their own posts.

The UI uses a high-contrast blue design with black input text, selectable blue stars for skill level, and white action-button text. The project uses **Cloud Firestore**, not Firebase Realtime Database. To remain suitable for a strict no-paid-service student setup, a selected cover image is resized/compressed before a small data URI is stored in the Firestore skill document. This is suitable for a classroom/demo app, not a large production image platform.

## Features

### Account Management

- Register using a unique username, email address, password, and password confirmation.
- Enforce case-insensitive unique usernames through `usernames/{lowercaseUsername}`.
- Sign in with Firebase email/password authentication.
- Keep the authenticated session and open the Skill Feed after restarting the app.
- Send a password-reset email from the Login page.
- Change password after confirming the current password.
- Securely log out from the navigation drawer.

### Skill Management

- Add exactly one cover image for each skill post.
- Enter a skill title, category, one-to-five skill level, and a 10–1024 character description.
- Preview the selected cover image before sharing.
- Resize and JPEG-compress selected images before saving them to a Firestore-safe size.
- View only the signed-in user’s posts on **My Skills**.
- Edit skill title, category, skill level, description, or cover image through an inline editor.
- Delete a skill after confirmation.

### Skill Discovery

- Browse a live RecyclerView feed of shared skill cards.
- Each card shows the cover image, skill title, category, level, username, date, and description.
- Search while typing by **skill title** or **category**.
- Search is case-insensitive: `Programming`, `programming`, and `PROGRAMMING` produce the same matches.
- Pull down to refresh the feed.

### Navigation and Security

- Navigation drawer: Feed, Add Skill, My Skills, Change Password, and Log Out.
- Drawer header displays the current username and email address.
- Firestore rules require authentication and enforce skill ownership.
- A user can only update/delete a document where the stored `uid` matches their Firebase Auth UID.
- Input validation, loading indicators, and network error feedback are included.

## Workflow

### New Learner

1. Open the app and select **Create an account**.
2. Enter a unique username, valid email address, password, and matching confirmation password.
3. Firebase Authentication creates the account and a Firestore transaction reserves the lowercase username.
4. The user is taken to the Skill Sharing Feed.

### Signed-In User

1. Browse skills on the Feed.
2. Search by skill title or category, for example Programming, Design, Language, or Music.
3. Open the drawer and select **Add skill**.
4. Select one local JPG/PNG cover image, enter the skill title/category, choose a level, and write a description.
5. Share the skill; it appears in the live feed.
6. Open **My Skills** to edit it or delete it after confirmation.
7. Use **Change password** or **Log out** when needed.

## Methodology

Skill Sharing follows a standard Android architecture suitable for a small Kotlin/Firebase project:

- **Kotlin + XML:** Kotlin controls behaviour; XML layouts define the mobile UI.
- **Single Activity + Fragments:** `MainActivity` hosts navigation and the drawer. Fragments provide Login, Register, Feed, Add Skill, My Skills, and Change Password pages.
- **Repository pattern:** `FirebaseRepository` keeps Firebase operations outside the UI layer.
- **Firebase Authentication:** Provides account creation, sign-in, session persistence, password reset, reauthentication, and password updates.
- **Cloud Firestore:** Stores user profiles, username reservations, and skill posts. Snapshot listeners provide live Feed/My Skills updates.
- **ImageCodec:** Uses Android’s Open Document picker, retains image read access, reduces image size, JPEG-compresses it, and creates a small data URI before posting.
- **Firestore Security Rules:** Enforce authenticated access and skill ownership on the server side.

## Application Benefits

- Gives learners and hobbyists a simple place to share useful knowledge.
- Keeps cover image, title, category, skill level, author, date, and description together in one readable card.
- Supports fast discovery with case-insensitive skill/category search.
- Lets contributors manage only their own posts without allowing them to modify another user’s skill.
- Uses a practical Firebase design for a small student demonstration project without paid APIs.

## Screenshots

> **Note:** The images below are blue UI mock-ups based on the implemented XML layouts. Replace files inside `docs/images/` with real emulator screenshots before publishing if runtime screenshots are required.

### Account Management

| Login | Create Account | Change Password |
|---|---|---|
| <img src="docs/images/login.png" alt="Login screen" width="220"> | <img src="docs/images/register.png" alt="Create account screen" width="220"> | <img src="docs/images/change_password.png" alt="Change password screen" width="220"> |

### Skill Discovery and Navigation

| Skill Feed and Search | Navigation Drawer |
|---|---|
| <img src="docs/images/feed.png" alt="Skill feed" width="250"> | <img src="docs/images/drawer.png" alt="Navigation drawer" width="250"> |

### Skill Creation and Management

| Add Skill | My Skills / Inline Edit |
|---|---|
| <img src="docs/images/create_skill.png" alt="Add skill screen" width="250"> | <img src="docs/images/my_skills.png" alt="My skills screen" width="250"> |

## Firebase Data Design

```text
users/{uid}
  uid, username, usernameLowercase, email, createdAt

usernames/{lowercaseUsername}
  uid, username

skills/{skillId}
  uid, username
  skillTitle, skillTitleLowercase
  category, categoryLowercase
  level, description, coverImageBase64
  createdAt, updatedAt
```

## Getting Started

1. Download or clone this repository.
2. Open the outer **`SkillSharing`** folder in Android Studio — do not open only the `app` folder.
3. Wait for Gradle sync to finish.
4. Create a Firebase project and register an Android app using this package name:

   ```text
   com.skillsharing.app
   ```

5. Download Firebase’s `google-services.json` file and place it here:

   ```text
   SkillSharing/app/google-services.json
   ```

6. Enable **Email/Password** at Firebase Console → Authentication → Sign-in method.
7. Create a **Cloud Firestore** database in Production mode.
8. At Firebase Console → Firestore Database → Rules, publish the contents of:

   ```text
   firebase/firestore.rules
   ```

9. Select an emulator/device and click **Run ▶** in Android Studio.

> Do not paste `firebase/firestore.rules` into **Realtime Database → Rules**. This project uses Cloud Firestore, so the rule formats differ.

## Requirements

- Android Studio with JDK 17 support
- Android SDK / emulator or a physical Android device running API 24 (Android 7.0) or newer
- Internet connection for Firebase services and Gradle dependency download
- Firebase project with Authentication and Cloud Firestore enabled
- `google-services.json` in `app/` (not included because it belongs to your Firebase project)

## Project Structure

```text
SkillSharing/
├── app/
│   ├── src/main/java/com/skillsharing/app/
│   │   ├── data/       # Firebase repository and SkillPost/UserProfile models
│   │   ├── ui/         # Activity, fragments, RecyclerView adapter
│   │   └── util/       # Image compression and view helpers
│   └── src/main/res/   # XML layouts, theme, navigation, menu, drawables
├── docs/images/        # README logo and UI mock-ups/screenshots
├── firebase/
│   ├── firestore.rules
│   └── storage.rules   # disabled reference; Cloud Storage is not used
├── README.md
└── build.gradle.kts
```

## Testing Checklist

- [ ] Invalid email, blank password, mismatch password, and duplicate username produce clear feedback.
- [ ] Restarting while signed in opens the Skill Feed.
- [ ] A skill cannot be shared without one cover image, a title, category, level, and valid description.
- [ ] Search matches skill title/category values without case sensitivity.
- [ ] A user can edit or delete only their own skills.
- [ ] An incorrect current password is rejected during password change.
- [ ] Logging out returns to Login; Back does not reopen authenticated pages.

## Contributions

This is a student project. Improvements and suggestions are welcome. Keep the free-plan requirement and Firebase security rules in mind when adding features. If the Firestore document structure changes, update `firebase/firestore.rules` at the same time.

## Contact

For project questions or feedback, replace this placeholder with your contact information:

```text
[Your email address]
```

## Author

**[Your Name]**  
**[Your Roll or Student ID]**  
**[Course Name]**  
*Department of [Department Name]*  
*[Institution Name]*  
**Year:** 2026
