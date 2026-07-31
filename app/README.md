# Amina's Store - Smart Workspace Assistant (SWA)

An autonomous, 100% on-device store management and business operations assistant built with **Jetpack Compose**, **Kotlin Coroutines & Flow**, **Room SQLite Database**, and an **On-Device Hybrid Agent Planner**.

---

## 🌟 Overview & Architecture

**Amina's Store SWA** is designed as a high-density operational intelligence dashboard for shop owners, retail managers, and small business operators. It processes natural language operational commands, voice commands, and document inputs locally without sending sensitive business data to external cloud servers.

### 🤖 Local AI Execution Engine & Transparency
- **Hybrid Intent Planner**: Commands are parsed locally using an on-device rule engine and intent model that maps natural language queries (e.g., *"Create an invoice for ₹2,450"*, *"Which products are low in stock?"*, *"Summarise today's sales"*) to strictly typed local database tools.
- **On-Device Reliability**: Runs with zero cloud dependencies, ensuring zero latency, offline resilience, and total data privacy.
- **Interactive Execution Lifecycle**: Commands stream step-by-step reasoning logs, display action confirmation previews for mutating operations (e.g., invoice generation, inventory updates), and render dismissible result cards directly within the main feed.

---

## 🛠️ Key Features

1. **Dashboard & Operational Intelligence (`/operate`)**:
   - **Key Business Metrics**: Real-time sales totals, low stock alerts, pending customer follow-ups, and on-device execution counts.
   - **Interactive Analytics Visualizer**: Hourly revenue trends and category distribution charts using Jetpack Compose canvas graphics.
   - **Natural Language & Voice Input**: Type or dictate operational requests with keyboard support (`ImeAction.Send`) and instant dismissal upon submission.
   - **Auto-Scroll & Result Visibility**: Automatic scrolling to reasoning outputs and response cards with manual dismiss affordances.

2. **Autonomous Workflows (`/workflows`)**:
   - Automated triggers for low stock reordering, pending payment reminders, and daily executive summaries.
   - One-tap rule toggle and execution logs.

3. **Business Records & Inventory (`/records`)**:
   - Detailed SQLite persistence powered by **Room**.
   - Manage stock items, unit costs, quantity thresholds, customer contact details, and invoice history.

4. **Knowledge Base (`/knowledge`)**:
   - Store policies, supplier contacts, and product specification documents.
   - File attachment and local document import parser.

5. **Settings & Hardware Controls (`/settings`)**:
   - On-Device AI Engine profile manager and reset options.
   - Voice assistant language and local database reset utilities.

---

## 📐 Responsive Design & Accessibility

- **Adaptive Layouts**:
  - **Wide Screens / Tablets / DeX**: Dual-column layout placing business metrics and analytics on the left, with live agent reasoning and operational logs on the right.
  - **Compact Phones**: Single-column vertical list with 2x2 grid metric cards for clear readability on high-density screens.
- **Material 3 Terminal Styling**: High-contrast dark theme (`SwaSurface`, `SwaAcidLime`, `SwaWarmOffWhite`) styled after industrial command centers.
- **Accessibility & Testability**: Every primary control includes a unique `testTag` for Robolectric unit testing and accessibility accessibility descriptions.

---

## 🧪 Tech Stack

- **UI Framework**: Jetpack Compose with Material Design 3
- **Language**: Kotlin
- **Database**: Room (SQLite) with KSP
- **Architecture**: MVVM with `StateFlow` and Clean Architecture Repository patterns
- **Asynchronous Execution**: Kotlin Coroutines & Flow
- **Testing**: Robolectric & Roborazzi local JVM test suites

---

## 🚀 Running Tests & Building

To verify and run unit tests locally:
```bash
gradle :app:testDebugUnitTest
```

To compile and build the debug APK:
```bash
compile_applet
```
