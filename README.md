**# CPU Scheduling Simulator**

A Java, OOP-based simulator for CPU scheduling. Implements **six**

classic algorithms, computes completion / waiting / turnaround time

and averages for each, and displays results in a **dark-mode desktop

GUI** with a styled table and a color-coded, multi-segment Gantt chart.

**## ✨ Algorithms implemented**

| Algorithm                            | Type           | Class                         |
| ------------------------------------ | -------------- | ----------------------------- |
| First Come First Serve               | Non-preemptive | `FCFSScheduler`               |
| Shortest Job First (SJF)             | Non-preemptive | `SJFScheduler`                |
| Shortest Remaining Time First (SRTF) | Preemptive     | `SRTFScheduler`               |
| Priority Scheduling                  | Non-preemptive | `PriorityScheduler`           |
| Priority Scheduling                  | Preemptive     | `PriorityPreemptiveScheduler` |
| Round Robin (configurable quantum)   | Preemptive     | `RoundRobinScheduler`         |

All six share the same `Scheduler` interface, so the GUI, console

report, and Gantt chart work identically regardless of which algorithm

runs — pick one from a dropdown and click Run.

**## ✨ Features**

- Clean, extensible OOP design (`Process`, `Scheduler` interface, one

class per algorithm — add a 7th algorithm without touching existing code)

- Dark-mode GUI with an algorithm dropdown, priority & quantum inputs

- Results table (start, completion, waiting, turnaround per process)

- Auto-computed averages

- Color-coded Gantt chart that correctly shows **multiple slices per

process** for preemptive algorithms (SRTF, Priority-Preemptive, Round Robin)

- Export report to a `.txt` file

- Console-only demo (`ConsoleDemo`) that runs and prints all six algorithms

**## 📁 Project Structure**

```text
CPU-Scheduler-Simulator/

├── src/
│   ├── Process.java                    # Process entity (arrival, burst, priority, results)
│   ├── ExecutionSegment.java            # One CPU time-slice, for Gantt chart / preemption
│   ├── Scheduler.java                  # Algorithm interface (extensible)
│   ├── FCFSScheduler.java              # First Come First Serve
│   ├── SJFScheduler.java               # Shortest Job First (non-preemptive)
│   ├── SRTFScheduler.java              # Shortest Remaining Time First (preemptive)
│   ├── PriorityScheduler.java          # Priority (non-preemptive)
│   ├── PriorityPreemptiveScheduler.java# Priority (preemptive)
│   ├── RoundRobinScheduler.java        # Round Robin (configurable quantum)
│   ├── ReportPrinter.java              # Console tabular output
│   ├── ConsoleDemo.java                # Terminal-only entry point (runs all 6)
│   ├── Theme.java                      # Dark color palette + styled-component factory
│   ├── RoundedPanel.java               # Rounded-corner card component
│   ├── RoundedButton.java              # Flat pill-shaped button component
│   ├── GanttChartPanel.java            # Segment-based dark-mode Gantt chart
│   └── SchedulerGUI.java               # Main GUI entry point
├── CPUSchedulerSimulator.jar           # Pre-built runnable jar (GUI)
└── README.md
```

**## ▶️ Run it**

**### Option A — Run the pre-built JAR (fastest)**

Requires only a JRE (Java 8+):

```bash
java -jar CPUSchedulerSimulator.jar
```

**Note:** The provided JAR was compiled with **Java 21**. If you get an `UnsupportedClassVersionError` while using Java 17, either use Java 21 to run the JAR or compile the source code using Java 17 as shown in Option B.

**### Option B — Compile from source using Java 17**

If you have **Java 17 JDK** installed:

```bash
cd src
javac *.java
java SchedulerGUI
```

To run the console-only version:

```bash
java ConsoleDemo
```

**### Option C — Run from VS Code**

Open the project folder in VS Code, open `src/SchedulerGUI.java`, and run the `main()` method using the Java extensions.

**## 🖥️ Using the GUI**

1. **Pick an algorithm** from the dropdown. If you choose *Round Robin*,

   a **Quantum** field appears — set the time slice (default 2).

2. **Add Processes** — enter PID / Arrival / Burst / Priority and click

   *Add Process* (Priority is only used by the two Priority algorithms;

   leave it at 0 otherwise). Or click *Load Sample* for demo data.

3. Click **▶ RUN SCHEDULER**.

4. View the results table (completion/waiting/turnaround per process,

   plus averages) and the Gantt chart underneath — for preemptive

   algorithms you'll see each process appear in **multiple colored

   slices** as it gets interrupted and resumed, with a legend below.

5. Click **Export Report (.txt)** to save a text report.

---

### Made with ❤️ by Shreya Verma
