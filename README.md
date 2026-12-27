# Meniscus - Step 1

## What each file does
- settings.gradle.kts   names the project and says where libraries come from
- build.gradle.kts      versions of the build tools
- gradle.properties     build settings
- app/build.gradle.kts  app ID, supported Android versions, libraries
- AndroidManifest.xml   tells Android the app's name and first screen
- MainActivity.kt       the screen itself (Kotlin + Compose)
- build.yml             tells GitHub to build the APK after every push
- debug.keystore        signs test builds

## Set up (Command Prompt)
First create an empty PRIVATE repo named meniscus on github.com (no README).
Save meniscus.zip to Downloads, then run:

    mkdir C:\dev-dan
    cd /d C:\dev-dan
    tar -xf "%USERPROFILE%\Downloads\meniscus.zip"
    cd meniscus
    git init
    git config user.name "Elodin-dot"
    git config user.email "YOUR_GITHUB_EMAIL"
    git add .
    git commit -m "Step 1: Meniscus skeleton"
    git branch -M main
    git remote add origin https://github.com/Elodin-dot/meniscus.git
    git push -u origin main

If mkdir says the folder already exists, carry on.

## Get the app on your phone
1. On the phone, open the repo on github.com and sign in.
2. Actions > latest run > wait for the green tick > download meniscus-apk.
3. Extract the download, tap app-debug.apk, allow installs from that app.
