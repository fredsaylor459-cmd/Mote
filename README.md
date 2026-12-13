# Stickover

> **Renamed Dec 13, 2026: Mote → Stickover.** Fred renamed this project from **Mote** to **Stickover**. The GitHub repository is still `fredsaylor459-cmd/Mote` until the repo rename is completed in GitHub Settings; the product name going forward is **Stickover**.

- **Live:** https://mote-eta-weld.vercel.app
- **What it is:** Stickover — floating sticky notes / extension floating notes that stick over your work.

---

<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/3de3211b-fc56-4bd8-959a-b3585c95106e

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.
