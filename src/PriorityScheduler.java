import java.util.ArrayList;
import java.util.List;

/**
 * Priority Scheduling — Non-Preemptive.
 *
 * Convention: LOWER priority number = HIGHER priority (runs first),
 * matching the standard OS textbook convention (priority 0 beats
 * priority 5). Among arrived processes, always pick the one with the
 * best (lowest) priority number; ties broken by arrival time.
 */
public class PriorityScheduler implements Scheduler {

    private final List<Process> input;
    private final List<Process> completedOrder = new ArrayList<>();
    private boolean hasRun = false;

    public PriorityScheduler(List<Process> processes) {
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
                        || p.getPriority() < next.getPriority()
                        || (p.getPriority() == next.getPriority() && p.getArrivalTime() < next.getArrivalTime())) {
                        next = p;
                    }
                }
            }

            if (next == null) {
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
        return "Priority Scheduling (Non-Preemptive)";
    }

    private void ensureRun() {
        if (!hasRun) throw new IllegalStateException("schedule() must be called before reading results.");
    }
}
