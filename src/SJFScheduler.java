import java.util.ArrayList;
import java.util.List;

/**
 * Shortest Job First (SJF) — Non-Preemptive.
 *
 * At every point the CPU is free, among all processes that have already
 * arrived, pick the one with the smallest burst time. Once started, a
 * process runs to completion (no preemption). Ties are broken by
 * earliest arrival time, then by original order.
 */
public class SJFScheduler implements Scheduler {

    private final List<Process> input;
    private final List<Process> completedOrder = new ArrayList<>();
    private boolean hasRun = false;

    public SJFScheduler(List<Process> processes) {
        this.input = new ArrayList<>(processes);
    }

    @Override
    public void schedule() {
        List<Process> remaining = new ArrayList<>(input);
        int currentTime = 0;

        while (!remaining.isEmpty()) {
            Process next = null;
            for (Process p : remaining) {
                if (p.getArrivalTime() <= currentTime) {
                    if (next == null
                        || p.getBurstTime() < next.getBurstTime()
                        || (p.getBurstTime() == next.getBurstTime() && p.getArrivalTime() < next.getArrivalTime())) {
                        next = p;
                    }
                }
            }

            if (next == null) {
                // Nobody has arrived yet — jump time forward to the next arrival.
                currentTime = remaining.stream().mapToInt(Process::getArrivalTime).min().orElse(currentTime);
                continue;
            }

            next.setStartTime(currentTime);
            currentTime += next.getBurstTime();
            next.setCompletionTime(currentTime);
            next.setTurnaroundTime(next.getCompletionTime() - next.getArrivalTime());
            next.setWaitingTime(next.getTurnaroundTime() - next.getBurstTime());

            completedOrder.add(next);
            remaining.remove(next);
        }
        hasRun = true;
    }

    @Override
    public List<Process> getProcesses() {
        return completedOrder;
    }

    @Override
    public double getAverageWaitingTime() {
        ensureRun();
        return completedOrder.stream().mapToInt(Process::getWaitingTime).average().orElse(0.0);
    }

    @Override
    public double getAverageTurnaroundTime() {
        ensureRun();
        return completedOrder.stream().mapToInt(Process::getTurnaroundTime).average().orElse(0.0);
    }

    @Override
    public String getAlgorithmName() {
        return "Shortest Job First (SJF - Non-Preemptive)";
    }

    private void ensureRun() {
        if (!hasRun) throw new IllegalStateException("schedule() must be called before reading results.");
    }
}
