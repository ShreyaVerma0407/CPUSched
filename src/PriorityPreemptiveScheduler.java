import java.util.ArrayList;
import java.util.List;

/**
 * Priority Scheduling — Preemptive.
 *
 * Same priority convention as {@link PriorityScheduler} (lower number =
 * higher priority), but a running process is preempted immediately if a
 * higher-priority process arrives. Implemented as a time-unit simulation,
 * identical in structure to {@link SRTFScheduler} but comparing priority
 * instead of remaining burst time.
 */
public class PriorityPreemptiveScheduler implements Scheduler {

    private final List<Process> input;
    private final List<Process> completedOrder = new ArrayList<>();
    private final List<ExecutionSegment> segments = new ArrayList<>();
    private boolean hasRun = false;

    public PriorityPreemptiveScheduler(List<Process> processes) {
        this.input = new ArrayList<>(processes);
        for (Process p : this.input) p.setRemainingBurstTime(p.getBurstTime());
    }

    @Override
    public void schedule() {
        int n = input.size();
        int finished = 0;
        int time = 0;
        String runningPid = null;
        int segmentStart = 0;

        int totalBurst = input.stream().mapToInt(Process::getBurstTime).sum();
        int maxArrival = input.stream().mapToInt(Process::getArrivalTime).max().orElse(0);
        int safetyLimit = totalBurst + maxArrival + 1;

        while (finished < n && time <= safetyLimit) {
            Process best = null;
            for (Process p : input) {
                if (p.getArrivalTime() <= time && p.getRemainingBurstTime() > 0) {
                    if (best == null
                        || p.getPriority() < best.getPriority()
                        || (p.getPriority() == best.getPriority() && p.getArrivalTime() < best.getArrivalTime())) {
                        best = p;
                    }
                }
            }

            String currentPid = (best == null) ? null : best.getPid();

            if (!java.util.Objects.equals(currentPid, runningPid)) {
                if (runningPid != null) {
                    segments.add(new ExecutionSegment(runningPid, segmentStart, time));
                }
                segmentStart = time;
                runningPid = currentPid;
            }

            if (best != null) {
                if (best.getStartTime() == -1) best.setStartTime(time);
                best.decrementRemainingBurstTime();

                if (best.getRemainingBurstTime() == 0) {
                    best.setCompletionTime(time + 1);
                    best.setTurnaroundTime(best.getCompletionTime() - best.getArrivalTime());
                    best.setWaitingTime(best.getTurnaroundTime() - best.getBurstTime());
                    completedOrder.add(best);
                    finished++;
                }
            }
            time++;
        }

        if (runningPid != null) {
            segments.add(new ExecutionSegment(runningPid, segmentStart, time));
        }
        hasRun = true;
    }

    @Override
    public List<Process> getProcesses() {
        return completedOrder;
    }

    @Override
    public List<ExecutionSegment> getGanttSegments() {
        return segments;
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
        return "Priority Scheduling (Preemptive)";
    }

    private void ensureRun() {
        if (!hasRun) throw new IllegalStateException("schedule() must be called before reading results.");
    }
}
