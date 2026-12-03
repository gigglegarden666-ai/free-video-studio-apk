# Free Video Studio - Android app (APK)
A native Android shell (WebView) around the Free Video Studio website. First launch asks for your server address
(the https link printed by the Colab notebook, or your PC address like http://192.168.1.20:7860). The gear button changes it later.
The AI itself runs on your GPU server; the phone only shows the app.

## Get the APK without installing anything (GitHub Actions, free)
1. Create a GitHub account and a new repository.
2. Upload ALL files of this folder (keep the .github folder).
3. Open the repo -> Actions -> "Build APK" -> Run workflow.
4. When it finishes, open the run -> Artifacts -> download FreeVideoStudio-apk -> unzip -> app-debug.apk.
5. Copy app-debug.apk to your phone, open it, allow "Install unknown apps", install.

## Or build locally
Install Android Studio, open this folder, press Build > Build APK(s).
