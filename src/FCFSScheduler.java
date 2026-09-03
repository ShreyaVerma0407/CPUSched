import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * First Come First Serve (FCFS) CPU scheduling algorithm.
 *
 * Rule: processes are executed strictly in order of arrival time.
 * If the CPU is idle waiting for the next process, time jumps forward.
 *
 *   completionTime  = time the process finishes execution
 *   turnaroundTime  = completionTime - arrivalTime
 *   waitingTime     = turnaroundTime - burstTime
 */
public class FCFSScheduler implements Scheduler {

    private final List<Process> processes;
    private boolean hasRun = false;

    public FCFSScheduler(List<Process> processes) {
        // Defensive copy so external mutation doesn't corrupt scheduler state
        this.processes = new ArrayList<>(processes);
    }

    @Override
    public void schedule() {
        // Stable sort by arrival time; ties keep original (insertion) order,
        // matching real FCFS behaviour for processes arriving simultaneously.
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));

        int currentTime = 0;
        for (Process p : processes) {
            if (currentTime < p.getArrivalTime()) {
                currentTime = p.getArrivalTime(); // CPU sits idle until the process arrives
            }
            p.setStartTime(currentTime);
            currentTime += p.getBurstTime();
            p.setCompletionTime(currentTime);

            int turnaround = p.getCompletionTime() - p.getArrivalTime();
            int waiting = turnaround - p.getBurstTime();

            p.setTurnaroundTime(turnaround);
            p.setWaitingTime(waiting);
        }
        hasRun = true;
    }

    @Override
    public List<Process> getProcesses() {
        return processes;
    }

    @Override
    public double getAverageWaitingTime() {
        ensureRun();
        return processes.stream().mapToInt(Process::getWaitingTime).average().orElse(0.0);
    }

    @Override
    public double getAverageTurnaroundTime() {
        ensureRun();
        return processes.stream().mapToInt(Process::getTurnaroundTime).average().orElse(0.0);
    }

    @Override
    public String getAlgorithmName() {
        return "First Come First Serve (FCFS)";
    }

    private void ensureRun() {
        if (!hasRun) {
            throw new IllegalStateException("schedule() must be called before reading results.");
        }
    }
}
