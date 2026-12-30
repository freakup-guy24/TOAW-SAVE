<div align="center">

# TOAW-SAVE

### Open-Source Android Notification Archive & Deleted-Message Notebook Vault

**Made by ASTRIX**

*Engineered for Android 8.0 through Android 17 (LineageOS / Capiva OS) with a Page-One Notebook UI, Android 12–17 Acrylic Hardware Blur, 3D Tactile Depth, and 100% offline SQLite storage.*

[![Made by ASTRIX](https://img.shields.io/badge/Made%20by-ASTRIX-E05A47?style=for-the-badge)](https://github.com/freakup-guy24/TOAW-SAVE)
[![Release](https://img.shields.io/badge/Release-v1.2.0-2B5B84?style=for-the-badge)](https://github.com/freakup-guy24/TOAW-SAVE/releases)
[![Android](https://img.shields.io/badge/Android-8.0%20--%2017%20(API%2026--36)-1A1917?style=for-the-badge&logo=android&logoColor=3DDC84)](app/build.gradle.kts)
[![ABIs](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86__64%20%7C%20Universal-1A1917?style=for-the-badge)](https://github.com/freakup-guy24/TOAW-SAVE/releases)
[![Privacy](https://img.shields.io/badge/Network-0%20Permissions%20(100%25%20Offline)-10B981?style=for-the-badge)](#privacy--zero-network-architecture)

</div>

---

## What is TOAW-SAVE?

**TOAW-SAVE** is an open-source, privacy-first notification & deleted-message vault. Whenever a watched app posts a notification—text message, `MessagingStyle` chat, or preview image—TOAW-SAVE saves it directly into your device's private app storage. If the sender later deletes or unsends it, **TOAW-SAVE keeps the original message intact and stamps it `DELETED`**.

You can add **any installed app** on your phone, separate **real deletions** from normal chat reads (`CLEARED` vs `DELETED`), and customize the entire UI.

---

## 4D Architecture & Time-Axis Explanation

TOAW-SAVE operates across **4 dimensions**: **3 spatial layers (`X, Y, Z`)** + the **4th dimension (`T` — real-time deletion timeline)**:

<div align="center">
  <img src="docs/preview-4d-architecture.svg" alt="TOAW-SAVE 4D Isometric Architecture Preview" width="100%"/>
</div>

| Layer / Time | Module | Technical Role |
| :--- | :--- | :--- |
| **`Z4` Presentation** | `Theme.kt` / `Components.kt` / `Screens.kt` | Renders **Notebook Ink**, **Acrylic Glass** (`RenderEffect` GPU blur on Android 12–17), and **3D Tactile** bevel cards. |
| **`Z3` Capture** | `ToawNotificationListener` | Parses `MessagingStyle`, `EXTRA_BIG_TEXT`, and notification preview bitmaps in real time. |
| **`Z2` Diff Engine** | `ToawDatabase.insertOrHandleMessage()` | Detects deletion notices (`"This message was deleted"`, `"unsent a message"`, etc.) without false-flagging read clears. |
| **`Z1` Vault** | `toaw_save.db` + `files/media/` | Local SQLite storage with deduplication (`5s`/`10s`/`30s`), auto-retention, and JSON / `.TXT` export. |
| **`T0 → T3` Flow** | Real-Time Pipeline | **`T0`** Incoming → **`T1`** Vaulted locally → **`T2`** Sender deletes → **`T3`** Original text preserved + `DELETED` stamp. |
