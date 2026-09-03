/**
 * Represents a single process to be scheduled on the CPU.
 * Pure data + behaviour for one process (OOP encapsulation).
 */
public class Process {

    private final String pid;          // Process identifier
    private final int arrivalTime;     // Time process arrives in ready queue
    private final int burstTime;       // CPU time required by the process
    private final int priority;        // Lower number = higher priority (used by Priority scheduling)

    // These are computed by a Scheduler, so they start unset (-1)
    private int startTime = -1;
    private int completionTime = -1;
    private int waitingTime = -1;
    private int turnaroundTime = -1;

    // Used internally by preemptive schedulers (SRTF, Priority-Preemptive, Round Robin)
    // to track how much burst time is left as the simulation progresses.
    private int remainingBurstTime;

    public Process(String pid, int arrivalTime, int burstTime) {
        this(pid, arrivalTime, burstTime, 0);
    }

    public Process(String pid, int arrivalTime, int burstTime, int priority) {
        if (arrivalTime < 0 || burstTime <= 0) {
            throw new IllegalArgumentException(
                "Arrival time must be >= 0 and burst time must be > 0 for process " + pid);
        }
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingBurstTime = burstTime;
    }

    // ---- Getters ----
    public String getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getPriority() { return priority; }
    public int getStartTime() { return startTime; }
    public int getCompletionTime() { return completionTime; }
    public int getWaitingTime() { return waitingTime; }
    public int getTurnaroundTime() { return turnaroundTime; }
    public int getRemainingBurstTime() { return remainingBurstTime; }

    // ---- Setters used by the Scheduler once it computes results ----
    public void setStartTime(int startTime) { this.startTime = startTime; }
    public void setCompletionTime(int completionTime) { this.completionTime = completionTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }
    public void setTurnaroundTime(int turnaroundTime) { this.turnaroundTime = turnaroundTime; }
    public void setRemainingBurstTime(int remainingBurstTime) { this.remainingBurstTime = remainingBurstTime; }
    public void decrementRemainingBurstTime() { this.remainingBurstTime--; }

    @Override
    public String toString() {
        return String.format(
            "Process{pid=%s, arrival=%d, burst=%d, completion=%d, waiting=%d, turnaround=%d}",
            pid, arrivalTime, burstTime, completionTime, waitingTime, turnaroundTime);
    }
}
