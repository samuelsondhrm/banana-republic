# Banana Republic

A Catan-style board game for 3 to 4 players, built with JavaFX, where you collect resources, build, and trade to win.

<p align="center"><img src="docs/preview.gif" alt="Players place a tower and roads, roll the dice, move the purple Nimon, steal and trade cards, and build a road" width="860"></p>

<p align="center"><sub>Shown at about 2.5x speed.</sub></p>

## Installation

### Prerequisites

**Technology Stack:**
- **Java**: 25 LTS
- **UI Framework**: JavaFX 25.0.1 (resolved automatically by Maven)
- **Build Tool**: Maven 3.9+
- **Testing**: JUnit 5 + TestFX + Monocle

**Required tools:**
- **JDK 25**
- **Maven 3.9+**

**Verify installation:**
```bash
java -version
mvn -version
```
### Quick Setup

* Setup and install dependencies
```bash
# in the project root, so the plugin API is built first
mvn clean install
```

* Run tests
```bash
mvn test
```

* Run app
```bash
cd main
mvn javafx:run
```
* Build artifact
```bash
mvn clean package
```

Output JAR:
- `main/target/banana-republic-game-1.0-SNAPSHOT.jar`

### Multiple JDKs on one machine

If you have several JDKs installed, ensure Maven uses Java 25.

* Linux/macOS
```bash
export JAVA_HOME=/path/to/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"
java -version
mvn -version
```

* macOS helper
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
export PATH="$JAVA_HOME/bin:$PATH"
```

* Windows PowerShell
```powershell
$env:JAVA_HOME="C:\Path\To\JDK-25"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
mvn -version
```

### Optional Makefile

This repository includes a minimal `makefile`, but it only wraps Maven commands and does not download SDKs:
- `make build` -> `mvn clean package`
- `make test` -> `mvn test`
- `make run` -> `cd main && mvn javafx:run`
- `make all` -> `mvn clean verify`

### Common Problems

#### Maven is not using Java 25

Check:

```bash
mvn -version
```

If Java version is not 25, set `JAVA_HOME` to JDK 25 and retry.

#### JavaFX runtime errors when launching

Run from the `main/` folder and force dependency refresh:

```bash
mvn -U clean javafx:run
```

#### TestFX/Monocle headless test issues

Run tests with Maven defaults first:

```bash
mvn test
```

If your local environment has graphics-related issues, use CI/autograder Linux environment as source of truth.

## Project Structure

```text
plugin-api/                 Interfaces shared by the game and its plugins
main/src/main/java/org/bananarepublic/
├── app/                    Session and game setup data
├── core/                   Board, cards, players, and game rules
├── plugin/                 Loads bot and card plugins
├── serial/                 Save and load games as JSON
└── ui/                     JavaFX screens, popups, and board view
plugins/                    Example bot and card plugins
docs/                       Project report
```

Course project for IF2010 Object-Oriented Programming, ITB.
