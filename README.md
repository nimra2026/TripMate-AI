# TripMate-AI
AI Based Smart Travel Planner Android Application
# ✈️ TripMate AI – Smart Travel Planner

**Plan Smarter. Travel Better.**

TripMate AI is an Android-based smart travel planning application designed to make travel planning easier and more organized. It helps users explore destinations, receive AI-based travel recommendations, plan trips and manage travel-related activities through a user-friendly mobile interface.

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Objectives](#-objectives)
- [Features](#-features)
- [Technologies Used](#-technologies-used)
- [Application Workflow](#-application-workflow)
- [Project Structure](#-project-structure)
- [Installation](#-installation)
- [Backend Information](#-backend-information)
- [Screenshots](#-screenshots)
- [Future Enhancements](#-future-enhancements)
- [Developer](#-developer)

---

## 📖 Project Overview

TripMate AI is an academic Android application focused on improving the travel planning experience. It provides destination exploration, personalized travel suggestions and tools for organizing trips.

The application uses a Java-based Android frontend, while its Flask and MySQL backend is maintained separately.

## 🎯 Objectives

- Make travel planning easier and more accessible.
- Help users discover travel destinations.
- Provide AI-based destination recommendations.
- Organize travel plans and bookings.
- Provide useful travel information through a mobile application.
- Improve the overall travel experience.

## 🌟 Features

| Feature | Description |
|---|---|
| 🔐 User Authentication | Registration and login |
| 👆 Fingerprint Authentication | Biometric/device credential authentication |
| 🏠 Home Dashboard | Main application dashboard |
| 🗺️ Explore Destinations | Discover popular travel destinations |
| 🤖 AI Recommendations | Get destination suggestions |
| 📅 Trip Planner | Organize travel plans |
| 🎫 Bookings | Manage booking information |
| 🌦️ Weather | View destination weather information |
| 🆘 Emergency Help | Emergency assistance functionality |
| 📔 Travel Diary | Travel memories and diary feature |
| ⭐ Reviews | Share travel feedback |
| 📶 Offline Fallback | Support for selected functionality when connectivity is unavailable |

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| Python | Backend programming |
| Flask | REST API development |
| MySQL | Database management |
| REST API | Frontend-backend communication |
| Git & GitHub | Version control and project hosting |

## 🔄 Application Workflow

1. User opens the TripMate AI application.
2. User registers or logs in.
3. User accesses the home dashboard.
4. User explores destinations.
5. User receives AI-based travel recommendations.
6. User plans trips and manages bookings.
7. User accesses additional features such as weather, emergency help and reviews.

## 📂 Project Structure

```text
TripMateAI/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/tripmateai/
│   │       │       ├── MainActivity.java
│   │       │       ├── LoginActivity.java
│   │       │       ├── SignupActivity.java
│   │       │       └── Other Activities
│   │       │
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   ├── drawable/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle
│
├── gradle/
├── .gitignore
├── build.gradle
├── settings.gradle
└── README.md
```

*Note: This is a simplified project structure. Actual files may differ.*

## 🚀 Installation

### Prerequisites

- Android Studio
- Android SDK
- Java Development Kit (JDK)
- Git

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/nimra2026/TripMate-AI.git
```

**2. Open the project**

Open Android Studio and select the cloned `TripMateAI` project folder.

**3. Sync Gradle**

Allow Android Studio to download the required dependencies and complete Gradle synchronization.

**4. Configure the backend**

If you want to use online features, configure and run the separately maintained Flask backend. Update the API base URL in the Android application according to your development environment.

**5. Run the application**

Connect an Android device or start an emulator, then click the Run button in Android Studio.

## 🖥️ Backend Information

The backend is maintained separately from this Android repository.

Backend technologies:

- Python
- Flask
- MySQL
- REST APIs

The Android application communicates with the backend through API requests for supported online functionality.

## 📸 Screenshots

Add actual application screenshots in this section.

Suggested screenshots:

- Login Screen
- Registration Screen
- Home Dashboard
- Explore Destinations
- AI Recommendations
- Trip Planner
- Bookings
- Weather Screen
- Emergency Help
- Reviews

Example Markdown:

```markdown
![Home Screen](screenshots/home.png)
```

## 🔮 Future Enhancements

- Improved offline functionality.
- More personalized travel recommendations.
- Enhanced trip management.
- Additional travel destinations.
- Improved user experience.
- More advanced travel assistance features.

## 👩‍💻 Developer

**Nimra Majid**

Computer Science Student | Aspiring AI & Software Developer

GitHub: [@nimra2026](https://github.com/nimra2026)

## 📌 Project Status

**Academic Project – Under Development**

---

⭐ If you find this project interesting, feel free to explore the repository!
