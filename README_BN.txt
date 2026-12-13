BABY AI - Android source project (free starter)

ফোন: Motorola Edge 50 Fusion / Android
ভাষা: বাংলা + English

এই ZIP-এ Android Studio project source আছে; compiled APK নয়। এই build environment-এ Android SDK/Gradle নেই, তাই এখানে APK compile করে দেওয়া সম্ভব হয়নি।

যা আছে:
- Foreground microphone service + ongoing notification
- Android SpeechRecognizer দিয়ে voice input
- Text-to-Speech reply
- YouTube/WhatsApp খোলা
- Settings খোলা
- Google Search
- Call command দিলে সরাসরি কল নয়, নিরাপদে dialer খোলে
- Alarm app খোলে, সময় ব্যবহারকারী বেছে নেন

সীমাবদ্ধতা:
- “Hey Baby” offline hotword detector নেই। Service চালু করলে Android-এর microphone notification দেখা যাবে এবং speech recognition চলবে; Android/OEM battery policy বা speech service এটিকে থামাতে পারে।
- সব app/data access সম্ভব নয়। Android permission/sandbox মেনে চলতে হবে।
- Free starter-এ cloud LLM/API নেই; arbitrary প্রশ্নের ChatGPT-মানের উত্তর দেয় না।
- Speech-to-text Android-এর installed recognition provider-এর ওপর নির্ভর করে; Bengali availability ভিন্ন হতে পারে।

APK বানানোর নিয়ম:
1. PC-তে Android Studio ইনস্টল করুন।
2. Android Studio > Open > এই BabyAI folder নির্বাচন করুন।
3. Gradle sync শেষ হতে দিন (প্রথমবার internet লাগবে)।
4. Build > Build Bundle(s) / APK(s) > Build APK(s) চাপুন।
5. app/build/outputs/apk/debug/app-debug.apk ফাইলটি ফোনে কপি করে install করুন।
6. ফোনে Settings থেকে এই app-এর Microphone permission দিন। Android 13+ হলে notification permission-ও দিন।
7. App খুলে START BABY AI চাপুন।

নিরাপত্তা: এই project call সরাসরি করে না; dialer খোলে যাতে আপনি নম্বর যাচাই করে কল করতে পারেন। SMS পাঠানো, WhatsApp message send, notification reading, contacts access ইত্যাদি এখনো যোগ করা হয়নি।
