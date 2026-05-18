[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/FE4lxIC7)

# Banana Republic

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
mvn clean install
```

* Run tests
```bash
mvn test
```

* Run app
```bash
mvn javafx:run
```
* Build artifact
```bash
mvn clean package
```

Output JAR:
- `target/if2010-oop2526-tubes2-1.0-SNAPSHOT.jar`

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
- `make run` -> `mvn javafx:run`
- `make all` -> `mvn clean verify`

### Common Problems

#### Maven is not using Java 25

Check:

```bash
mvn -version
```

If Java version is not 25, set `JAVA_HOME` to JDK 25 and retry.

#### JavaFX runtime errors when launching

Run from project root and force dependency refresh:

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
tugas-besar-2-oop/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   └── resources/
│   └── test/java/org/example/
├── pom.xml
├── makefile
└── README.md
```

## Credits

