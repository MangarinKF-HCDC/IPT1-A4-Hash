# Firebase setup

Download the Android configuration file from your Firebase project settings and place it at `app/google-services.json` before building. This file is ignored by Git. Use the Firebase project configured for this application, or register the application ID in your own project.

Enable Email/Password in Firebase Authentication and configure Cloud Firestore security rules for the account data used by the app.

Review the Firebase API key restrictions in Google Cloud Console. Firebase client API keys are public identifiers when appropriately restricted; they do not replace Authentication or Firestore security rules. Do not use this key for unrelated Google Cloud APIs.
