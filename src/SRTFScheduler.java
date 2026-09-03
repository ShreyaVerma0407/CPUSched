import java.util.ArrayList;
import java.util.List;

/**
 * Shortest Remaining Time First (SRTF) — Preemptive SJF.
 *
 * Time-unit simulation: at every tick, among all arrived & unfinished
 * processes, the CPU runs whichever has the smallest *remaining* burst
 * time. If a newly arrived process has less remaining time than the one
 * currently running, it preempts it. Consecutive ticks on the same
 * process are merged into one Gantt segment.
 */
public class SRTFScheduler implements Scheduler {

    private final List<Process> input;
    private final List<Process> completedOrder = new ArrayList<>();
    private final List<ExecutionSegment> segments = new ArrayList<>();
    private boolean hasRun = false;

    public SRTFScheduler(List<Process> processes) {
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
            Process shortest = null;
            for (Process p : input) {
                if (p.getArrivalTime() <= time && p.getRemainingBurstTime() > 0) {
                    if (shortest == null
                        || p.getRemainingBurstTime() < shortest.getRemainingBurstTime()
                        || (p.getRemainingBurstTime() == shortest.getRemainingBurstTime()
                            && p.getArrivalTime() < shortest.getArrivalTime())) {
                        shortest = p;
                    }
                }
            }

            String currentPid = (shortest == null) ? null : shortest.getPid();

            // Close off the previous segment whenever the running process changes.
            if (!java.util.Objects.equals(currentPid, runningPid)) {
                if (runningPid != null) {
                    segments.add(new ExecutionSegment(runningPid, segmentStart, time));
                }
                segmentStart = time;
                runningPid = currentPid;
            }

            if (shortest != null) {
                if (shortest.getStartTime() == -1) shortest.setStartTime(time);
                shortest.decrementRemainingBurstTime();

                if (shortest.getRemainingBurstTime() == 0) {
                    shortest.setCompletionTime(time + 1);
                    shortest.setTurnaroundTime(shortest.getCompletionTime() - shortest.getArrivalTime());
                    shortest.setWaitingTime(shortest.getTurnaroundTime() - shortest.getBurstTime());
                    completedOrder.add(shortest);
                    finished++;
                }
            }
            time++;
        }

        // Close the final open segment, if the CPU was running something at the end.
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
        return "Shortest Remaining Time First (SRTF - Preemptive)";
    }

    private void ensureRun() {
        if (!hasRun) throw new IllegalStateException("schedule() must be called before reading results.");
    }
}
