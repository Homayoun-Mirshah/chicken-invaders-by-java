# Chicken Invaders

This project is a simple version of the Chicken Invaders game.  
It was made with Java for the Advanced Programming course.

## Student Information

- **Name:** Seyyed Mohammad Hassan Mirshahvalad
- **Student ID:** 40233073
- **GitHub Repository:** https://github.com/Homayoun-Mirshah/chicken-invaders-by-java.git

## Current Features

The following parts are currently implemented:

- Main menu
- User registration and login
- SQLite database for user accounts
- Four playable levels
- Normal, Fast, and Zigzag enemies
- Level 4 boss fight
- Boss entrance, health bar, attack patterns, and enraged mode
- Player movement and shooting
- Score and lives system
- Enemy eggs and player bullets
- Pause and return to the main menu
- Explosion effects
- Power-ups:
  - Add Fire
  - Rapid Fire
  - Extra Life
  - Shield
  - Freeze

## Requirements

To run the project, you need:

- JDK 17 or newer
- IntelliJ IDEA or another Java IDE
- SQLite JDBC driver

The SQLite JDBC `.jar` file is placed in the `lib` folder.

## How to Run

1. Download or clone the project.
2. Open the project folder in IntelliJ IDEA.
3. Open **File > Project Structure > Libraries**.
4. Add the SQLite JDBC `.jar` file from the `lib` folder.
5. Make sure the project SDK is JDK 17 or newer.
6. Run the following class:

```text
chickeninvaders.Main
```

The `game.db` database file is created automatically when the program starts.

## Game Controls

| Key | Action |
|---|---|
| `Right Arrow` or `D` | Move right |
| `Left Arrow` or `A` | Move left |
| `Up Arrow` or `W` | Move up |
| `Down Arrow` or `S` | Move down |
| `Space` | Shoot |
| `P` | Pause or resume |
| `Esc` | Return to the main menu |

## Database

The project uses SQLite.

The database is currently used for:

- Creating user accounts
- Checking duplicate usernames
- Logging users in
- Keeping the current logged-in user in the program session

The database file is:

```text
game.db
```

## Main Packages

```text
chickeninvaders/
├── app/        Main window and user session
├── db/         Database and DAO classes
├── entities/   Plane, enemies, projectiles, boss, and power-ups
├── game/       Main game logic and managers
├── model/      User and score models
├── ui/         Main menu, login, and registration panels
└── util/       Asset, font, and UI helper classes
```

## Current Project Status

The current playable version contains Levels 1 to 4.  
Level 4 is a boss fight.
