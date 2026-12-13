# BabyAI Android starter

This is a starter Android project for a Bengali/English voice assistant.

## Build without a PC
1. Upload the contents of this folder to the root of your GitHub repository, keeping the folder structure.
2. Open the repository's Actions tab.
3. Select **BabyAI APK Builder**, choose **Run workflow**, and run it on `main`.
4. When the run succeeds, open the run and download the `BABY-AI-APK` artifact.
5. Extract the ZIP and install `app-debug.apk` on your Android phone.

## Notes
- This is a free starter, not a full system-control assistant.
- It uses Android's installed speech recognition provider and may need internet.
- Bengali recognition depends on the provider's language support.
- It opens apps/settings/search/dialer/alarm UI; it does not silently place calls or send messages.
- No offline hotword ("Hey Baby") or cloud LLM is included.
- Android may restrict microphone foreground services and background listening.
