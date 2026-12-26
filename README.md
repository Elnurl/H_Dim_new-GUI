# H DIMENSION

Local Java Swing desktop console for fleet monitoring. The app opens a light fleet-console window. The header starts with an Add mission control. It is frontend-only: there is no telemetry engine and no AI backend. Screens start empty. Loading and Error are UI preview states, not live data.

## What it does

- Top navigation: Fleet, Monitoring, AI SatOps, Reports, Activity and Log, Administration
- Mission switcher, search, alerts, profile, and a status bar
- Monitoring pages: Quick Actions, Model Development, Analysis / ML, Data Import, Visualization
- Empty tables and forms, with actions disabled when no data exists
- New tab and add mission dialogs
- Notifications empty state
- A status-bar **UI state** selector for Empty, Loading, and Error

## Requirements

JDK 17 or newer:

```sh
java -version
javac -version
```

The interface font is Inter. The license is in `resources/fonts/OFL.txt`. Logo files stay in `resources/`.

Clone:

```bat
git clone https://github.com/Elnurl/H_Dim_new-GUI.git h-dimension
cd h-dimension
```

## Windows

In the project folder, from Command Prompt or PowerShell:

```bat
git pull
run.bat
```

`run.bat` looks for a JDK on PATH and in common install folders such as `C:\Program Files\Microsoft`.

For a single JAR:

```bat
build-jar.bat
java -jar dist\h-dimension.jar
```

## macOS and Linux

```sh
chmod +x run.sh
./run.sh
```

For a single JAR:

```sh
chmod +x build-jar.sh
./build-jar.sh
java -jar dist/h-dimension.jar
```

## Using the console

1. Start on **Fleet**. The empty cards show the welcome strip, Status and Last Update, Monitoring Tabs Overview, and Pending Retrain Signals.
2. Click **Add mission** in the header and name the mission. After a mission exists, the header shows its name and a menu with **Add+**.
3. Open **Monitoring**, then **New tab**. The Configure Monitoring Tab dialog covers data source, models, schedule, mission modes, and email alerts. After the tab is created, Quick Actions, Model Development, Analysis / ML, Data Import, and Visualization become available.
4. Use the status-bar **UI state** control to preview Loading and Error. Those options are labeled UI states and do not fetch telemetry.

`design-preview/` is a local HTML layout reference only. The desktop app does not load sample telemetry, names, alerts, or report rows from that preview.
