<p align="center">
  <img src="app/src/main/res/drawable-nodpi/logo.png" alt="FitnessDay1 logo" width="140">
</p>

<h1 align="center">FitnessDay1</h1>

<p align="center">
  <b>A free, privacy-first calorie and fitness tracker for Android, built for Filipino meals.</b><br>
  Log fast. Scan, speak, or quick add. Your data stays on your phone.
</p>

<p align="center">
  <img src="https://github.com/matchm3hh/fitnessday1/actions/workflows/build.yml/badge.svg" alt="Build status">
  <img src="https://img.shields.io/badge/Android-8.0%2B-8DBB0A" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-black" alt="Kotlin and Jetpack Compose">
</p>

---

## Why FitnessDay1?

Most calorie trackers are built around foreign foods, hide the basics behind a paywall, and want your account and your data.
FitnessDay1 is different:

- **Made for Filipino plates.** Adobo, sinigang, tapsilog, kakanin, street food, and more, with Tagalog search words like *kanin, manok, baboy, isda, itlog, kape*.
- **Private by design.** No account, no sign-up, no ads, no tracking. Everything is stored on your device.
- **Fast to log.** A big **+** button in the middle, a quick add for calories, barcode scan, and voice search.
- **Honest when you go over.** A clear warning on the calorie bar and a one-time alert, with no shaming.

## Features

### Logging
- **Daily diary** with Breakfast, Lunch, Dinner, and Snacks
- **Exact log time** on every entry (for example 9:30 PM, 320 kcal)
- **Quick add calories**, reachable from the Log tab, the + menu, and the food screen
- **Barcode scanner** powered by Open Food Facts
- **Voice search** and **smart search** that understands several words and common Tagalog terms
- **200+ foods** with calories, protein, carbs, and fat, and fiber, sugar, and sodium for many of them
- **Custom foods** you can create, edit, and delete, plus **favorites**, **recent foods**, and **My meals**
- **Copy yesterday's meals** in one tap
- **What to eat?** suggestions that fit your remaining calories and protein
- **Special day mode** for fiestas and birthdays, which pauses over-limit alerts for that day
- **Share my day**: a clean progress card you can send to friends, with the details you choose
- **Water tracker**, **exercise log**, daily **notes**, and **intermittent fasting** timer

### Goals and progress
- **TDEE calculator** during setup with age, height, and weight scroll pickers (cm or ft, kg or lb)
- **Guided onboarding** with goals, habits, activity level, and weekly goal
- **Dashboard** with a calorie ring, a **This week** Mon to Sun mini-bar chart, macros, nutrients, streak, and weight
- **Goals tab** with weight chart (1W to All), goal-weight journey, waist log, and 7 and 30 day reports

### Helpful nudges
- **Reminders** for breakfast, lunch, dinner, and water at times you choose
- **Over-limit warning** icon on the calorie bar and a notification when you pass your limit (you can turn it off)

### Your data, your control
- **Backup and restore** to a file you choose
- Light, dark, or system **theme**
- Built-in **About, privacy, and disclaimer** screen

## Roadmap (ideas, not promises)

- Tagalog language option
- Home screen widget for calories left
- More Filipino foods and fuller nutrient data
- Sleep and blood pressure trackers
- Gentle weekly planning tools
- Play Store release

## Tech stack

- Kotlin and Jetpack Compose (Material 3)
- Google code scanner (ML Kit) for barcodes
- Open Food Facts API for product data
- AlarmManager and notifications for reminders and alerts
- GitHub Actions for builds

## Build

**Easiest:** open the **Actions** tab, run **Build debug APK**, and download the APK from the run's **Artifacts**.

**Android Studio:** open this folder, let Gradle sync, and press Run.

## Privacy

The app has no account and sends nothing to our servers. A scanned barcode number is sent to Open Food Facts to look up the product.
Read the full policy in [`docs/privacy.html`](docs/privacy.html) or inside the app under **Profile, About, privacy and disclaimer**.

## Disclaimer

FitnessDay1 gives estimates for general information only. It is **not medical advice**. Calorie and nutrient values are approximate.
Talk to a doctor or registered dietitian before changing your diet or exercise.

## Credits

Barcode product data comes from [Open Food Facts](https://openfoodfacts.org), available under the [Open Database License (ODbL)](https://opendatacommons.org/licenses/odbl/1-0/).
