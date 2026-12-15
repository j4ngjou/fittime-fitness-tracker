[README.md](https://github.com/user-attachments/files/36370049/README.md)# FitTime – Fitness Tracker Desktop App

FitTime is a desktop fitness tracking app built with **Scala 3** and **ScalaFX**. Users create an account, log cardio and strength workouts, review their workout history and see their progress in an analytics view. All data is stored locally in an **SQLite** database.

The project is inspired by UN Sustainable Development Goal 3, *Good Health and Well-being*.


<img width="601" height="533" alt="image" src="https://github.com/user-attachments/assets/62ae7efd-6e34-49f6-8f7d-f921adfea6d9" />

<img width="603" height="540" alt="image" src="https://github.com/user-attachments/assets/b116a347-d483-44ad-9467-e6554d99ee7d" />

<img width="602" height="435" alt="image" src="https://github.com/user-attachments/assets/2caf85b2-80f2-4a83-a857-1511d96b9705" />

## Features

- **Accounts:** register and log in with an email and password
- **Workout logging:** record cardio (distance and duration) and strength (body part, weight and reps) sessions
- **Calories:** estimated calories burned for each workout
- **History:** view and delete past workouts
- **Analytics:** charts and summaries of your activity over time
- **Persistent storage:** workouts are saved per user in SQLite

## Tech stack

| Area | Technology |
|---|---|
| Language | Scala 3 |
| GUI | ScalaFX / JavaFX with FXML views and CSS styling |
| Database | SQLite (sqlite-jdbc) |
| Build tool | sbt |

## Project structure

```
src/main/scala/fittime/
├── MyApp.scala        # Application entry point and scene navigation
├── model/             # Domain classes (User, Activity, Cardio, Strength)
├── view/              # FXML controllers and styling
└── util/              # Database layer (connection setup, users, workouts)
src/main/resources/fittime/view/   # FXML layouts
```

### Object-oriented design

- **Abstraction and polymorphism:** `Activity` is an abstract class. `Cardio` and `Strength` override `caloriesBurned` and `description`, so the rest of the app treats every workout the same way.
- **Encapsulation:** database access sits in the `util` layer (`Database`, `UserDatabase`, `WorkoutDatabase`), keeping SQL out of the UI controllers.
- **Separation of concerns:** models, views (FXML and controllers) and data access are kept in separate packages.

## Getting started

### Requirements
- JDK 17 or later
- [sbt](https://www.scala-sbt.org/)

### Run
```bash
git clone https://github.com/j4ngjou/fittime-fitness-tracker.git
cd fittime-fitness-tracker
sbt run
```

On first launch the app creates a local `fittime.db` file with the required tables.

## Future improvements

- Hash passwords instead of storing them as plain text
- Add unit tests for the model and database layers
- Export workout history to CSV

## Author

**Lee Jang Jou** · [LinkedIn](https://www.linkedin.com/in/lee-jang-jou)

