# Sports Team Selection System

A Java console application that helps a coach register players, rate them on three skills and build a five-player practice group. Data is stored in plain text files, so it persists between runs.

## Project Overview

Coaches often keep player details in notebooks and chats, with no common way to compare players and no record of who was picked. This application gives the coach one menu to:

1. Register players (Attacker or Defender)
2. View all players
3. Update ratings
4. Assign a player to a practice slot
5. Clear a practice slot
6. View and save a practice-group report

## Features

- **Two player roles:** `Attacker` and `Defender`, both extending an abstract `Player` class.
- **Three ratings per player:** Fitness, Speed and Teamwork, each 0–10. The total rating is out of 30.
- **Unique identity:** auto-incremented player ID and a unique jersey number (1–99).
- **Practice group of 5 slots:** a slot value of `0` means empty, and the same player cannot occupy two slots.
- **Report:** lists each slot, the group total rating and the average player total, with an option to save it to `data/report.txt`.
- **Input validation:** menu input is re-prompted until valid. Names cannot be blank or contain `|`.
- **Safe persistence:** files are written to a temporary file and then moved into place. If a save fails, the in-memory change is rolled back.
- **Corrupt-file detection:** invalid data files are rejected at startup with the file name and line number.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Storage | Plain text files in `data/` (Java NIO `Files`, `BufferedReader`, `BufferedWriter`) |
| Interface | Console (`Scanner`) |
| IDE | Eclipse project (`.project`, `.classpath` included), also works from the command line |
| Concepts | Abstraction, inheritance, polymorphism, encapsulation, collections, exception handling |

## Project Structure

```
Sports_Team_Selection/
├── src/
│   ├── module-info.java
│   └── com/java/
│       ├── Main/MainProgram.java            # console menu and input handling
│       ├── TService/TeamService.java        # business rules, rollback, report
│       ├── Player/Player.java               # abstract base class
│       ├── ChldClasses/Attacker.java
│       ├── ChldClasses/Defender.java
│       ├── FivePlayerPractice/PracticeGroup.java   # the 5 slots
│       └── FileManaging/FileManager.java    # loading and saving files
└── data/
    ├── players.txt
    ├── team.txt
    └── report.txt
```

## Setup and Run

### Prerequisites

- JDK 21 (the version this project was built with). Check with `java -version`.

### Command line

Run these from the `Sports_Team_Selection` folder. The `data/` folder is found relative to where you run the program, so run it from this folder.

```bash
# compile
mkdir -p out
javac -d out $(find src -name "*.java")

# run
java -cp out com.java.Main.MainProgram
```

On Windows PowerShell:

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.java.Main.MainProgram
```

### Eclipse

1. Choose **File → Import → Existing Projects into Workspace** and select the `Sports_Team_Selection` folder.
2. Right-click `MainProgram.java` and choose **Run As → Java Application**.

## Environment Variables

None. The application needs no environment variables or configuration files.

## API / Database Notes

- There is **no REST API** and **no database**. All data is stored in `data/`, which is created automatically if missing.
- `players.txt` has one player per line: `id|ROLE|name|jersey|fitness,speed,teamwork`

  ```
  1|ATTACKER|Pegasys|12|9,9,9
  ```
- `team.txt` has one line of five player IDs, where `0` means an empty slot: `3,1,0,0,0`
- `report.txt` is written only when the coach chooses to save a report.
- Do not edit the files by hand unless you keep the format. Invalid IDs, duplicate jersey numbers or malformed lines stop the program at startup with an error message.

## Sample Report Output

```
=== PRACTICE GROUP REPORT ===
Slot 1: [ID 3] Tharun (ATTACKER) - Total Rating: 28
Slot 2: [ID 1] Pegasys (ATTACKER) - Total Rating: 27
Slot 3: Empty
Slot 4: Empty
Slot 5: Empty
-----------------------------
Selected: 2 | Group total rating: 55
Average player total: 27.50
```

## Future Improvements

- Auto-select the best five players by total rating
- Balance attackers and defenders in a group
- Replace text files with a database (MySQL via JDBC)
- Expose the service layer as a Spring Boot REST API with a web front end

## Team Member Contributions

This is a solo project. The author designed and implemented everything:

- Domain model: `Player`, `Attacker`, `Defender`
- Business logic: `TeamService` and `PracticeGroup`
- Persistence: `FileManager` with safe writes and validation
- Console interface: `MainProgram`
- Documentation and presentation
