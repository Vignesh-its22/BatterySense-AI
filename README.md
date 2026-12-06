# BatterySenseAI

**Intelligent USB Power Monitoring and Charging Behaviour Analysis**

---

## Abstract

**BatterySenseAI** is a Java-based desktop monitoring and analytics application designed to track real-time USB power delivery and charging behaviour from an ESP32 microcontroller. The system acquires live electrical and thermal telemetry (voltage, current, power, and temperature) over a serial interface, stores historical readings in a MySQL database, classifies charging states using a WEKA J48 Decision Tree machine learning model, exposes remote telemetry access via Java RMI, and visualizes live metrics, alerts, and CSV exports through a Java Swing desktop dashboard.

---

## Objectives

* **Real-Time Telemetry Acquisition:** Read live USB voltage, current, power, and temperature measurements from an ESP32 over USB serial communication (`jSerialComm`).
* **Intelligent Charging Classification:** Classify charging behaviour into `NORMAL`, `HIGH_POWER`, `LOW_POWER`, and `TEMPERATURE_ALERT` states using a WEKA J48 Decision Tree classifier alongside rule-based power analysis.
* **Persistent Data Storage:** Log and query sensor readings in a MySQL database (`batterysense_db`) using JDBC.
* **Interactive Desktop Dashboard:** Provide a Swing GUI (`BatterySenseDashboard`) with start/stop monitoring controls, live status updates, alert management, and CSV export.
* **Distributed Access:** Support remote sensor data querying through a Java RMI service (`RMIServer` / `RMIClient`).

---

## System Architecture

```text
+-------------------+      USB Serial (115200 baud)      +-------------------------+
|   ESP32 Hardware  | ---------------------------------> |   ESP32SerialReader     |
| (Voltage/Current/ |     "DATA,..." telemetry frames    |     (jSerialComm)       |
|   Temp Sensors)   |                                    +------------+------------+
+-------------------+                                                 |
                                                                      v
+---------------------------------------------------------------------+------------+
|                              Main Application (Main.java)                        |
|                                                                                  |
|  +----------------------+    +-----------------------+    +-------------------+  |
|  | SensorDataManager    |    |  WekaPowerClassifier  |    |   PowerAnalyzer   |  |
|  | (In-memory buffer)   |    |  (WEKA J48 Model)     |    |  (Power metrics)  |  |
|  +----------+-----------+    +-----------+-----------+    +---------+---------+  |
|             |                            |                          |            |
|             +----------------------------+--------------------------+            |
|                                          |                                       |
|                   +----------------------+----------------------+                |
|                   v                                             v                |
|      +-------------------------+                   +-------------------------+   |
|      | BatterySenseDashboard   |                   |   SensorRepository      |   |
|      | (Swing GUI & CSV Export)|                   |   (MySQL via JDBC)      |   |
|      +-------------------------+                   +------------+------------+   |
+-----------------------------------------------------------------|----------------+
                                                                  v
                                                     +-------------------------+
                                                     | MySQL (batterysense_db) |
                                                     +------------+------------+
                                                                  ^
                                                                  |
                                                     +------------+------------+
                                                     |  Java RMI (Port 1099)   |
                                                     |  RMIServer / RMIClient  |
                                                     +-------------------------+
```

> **Note:** The ESP32 Arduino firmware (`.ino`) and MySQL database schema (`.sql`) scripts are **not currently present** in this project folder and should be added separately if needed.

---

## Hardware Components

Based on the serial telemetry protocol expected by `ESP32SerialReader` and `Main`:

* **ESP32 Development Board** (communicating over USB Serial, default `COM9` at `115200` baud)
* **USB Power / Voltage & Current Sensor** (e.g., INA219 or equivalent voltage/current sensing circuit)
* **Temperature Sensor** (for monitoring battery/charger thermal state)
* **USB Data Cable & Host PC**

---

## Software Technologies

* **Language:** Java 17
* **Build & Dependency Management:** Apache Maven (`maven-compiler-plugin` 3.13.0, `exec-maven-plugin` 3.8.0)
* **Machine Learning:** WEKA (`nz.ac.waikato.cms.weka:weka-stable:3.8.6` — J48 Decision Tree)
* **Database:** MySQL (`com.mysql:mysql-connector-j:9.5.0`)
* **Serial Communication:** jSerialComm (`com.fazecast:jSerialComm:2.11.0`)
* **GUI Framework:** Java Swing (`javax.swing`)
* **Distributed Computing:** Java RMI (`java.rmi`)
* **Testing:** JUnit 4 (`junit:junit:4.13.2`)

---

## Project Modules

All Java source packages reside under `src/main/java/com/batterysense/`:

| Package | Key Classes | Responsibility |
| :--- | :--- | :--- |
| `main` | `Main.java` | Application entry point; trains WEKA model, launches dashboard, and orchestrates monitoring thread & CSV export. |
| `sensor` | `ESP32SerialReader.java`, `SensorSimulator.java` | Serial port connection and `DATA,...` frame parsing from ESP32, plus simulated sensor data support. |
| `model` | `SensorData.java` | Data model representing a sensor reading (voltage, current, power, temperature, status, timestamp). |
| `ai` | `WekaPowerClassifier.java`, `PowerAnalyzer.java`, `WekaTest.java` | WEKA J48 Decision Tree training/classification and power analysis utilities. |
| `database` | `DatabaseConnection.java`, `SensorRepository.java`, `DatabaseTest.java` | MySQL JDBC connection management and sensor record persistence. |
| `datastructure` | `SensorDataManager.java` | In-memory management of collected `SensorData` records. |
| `dashboard` | `BatterySenseDashboard.java` | Java Swing desktop UI with live telemetry display, alerts panel, and monitoring/export controls. |
| `rmi` | `SensorService.java`, `SensorServiceImpl.java`, `RMIServer.java`, `RMIClient.java` | Java RMI server (port `1099`, bound as `BatterySenseService`) and client for remote access. |
| `utils` | `PowerCalculator.java` | Helper calculations for electrical power metrics. |

---

## Installation Instructions

### Prerequisites

* **Java Development Kit (JDK) 17** or higher
* **Apache Maven 3.8+**
* **MySQL Server** running locally on port `3306`

### Setup Steps

1. **Clone the repository:**
   ```bash
   git clone <your-repository-url>
   cd BatterySenseAI
   ```

2. **Configure MySQL Database & Environment Variables:**
   * Ensure MySQL is running on `localhost:3306` and create the `batterysense_db` database along with its required table(s). *(Note: SQL schema scripts are not currently included in this repository.)*
   * `DatabaseConnection.java` reads database credentials from environment variables (`BATTERYSENSE_DB_USER` and `BATTERYSENSE_DB_PASSWORD`, plus an optional `BATTERYSENSE_DB_URL` which defaults to `jdbc:mysql://localhost:3306/batterysense_db`).
   * Set the environment variables before running the application:
     * **Windows (PowerShell):**
       ```powershell
       $env:BATTERYSENSE_DB_USER="your_mysql_username"
       $env:BATTERYSENSE_DB_PASSWORD="your_mysql_password"
       # Optional override:
       # $env:BATTERYSENSE_DB_URL="jdbc:mysql://localhost:3306/batterysense_db"
       ```
     * **Windows (Command Prompt):**
       ```cmd
       set BATTERYSENSE_DB_USER=your_mysql_username
       set BATTERYSENSE_DB_PASSWORD=your_mysql_password
       ```
     * **Linux / macOS:**
       ```bash
       export BATTERYSENSE_DB_USER="your_mysql_username"
       export BATTERYSENSE_DB_PASSWORD="your_mysql_password"
       ```

3. **Configure Serial Port:**
   * Connect your ESP32 running compatible `DATA,...` serial firmware *(note: ESP32 firmware is not currently included in this repository)*.
   * Update `SERIAL_PORT` (default `COM9`) and `BAUD_RATE` (default `115200`) in `src/main/java/com/batterysense/main/Main.java` if your device uses a different port.

4. **Build the project with Maven:**
   ```bash
   mvn clean compile
   ```

---

## Execution Procedure

### Run the Main Dashboard Application

```bash
mvn exec:java -Dexec.mainClass="com.batterysense.main.Main"
```

1. On startup, the application trains the WEKA J48 model and opens the **BatterySenseDashboard** window.
2. Click **Start Monitoring** to begin reading telemetry from the configured ESP32 serial port.
3. View real-time power metrics and alerts, export readings to CSV, or click **Stop Monitoring** when finished.

### Run the Java RMI Server (Optional)

```bash
mvn exec:java -Dexec.mainClass="com.batterysense.rmi.RMIServer"
```

Starts the RMI registry on port `1099` with service name `BatterySenseService`.

### Run Unit Tests

```bash
mvn test
```
