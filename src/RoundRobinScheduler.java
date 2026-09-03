import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Round Robin (RR) — Preemptive, with a configurable time quantum.
 *
 * Uses a proper ready queue: processes run for at most `quantum` time
 * units, then (if not finished) go to the back of the queue. Newly
 * arrived processes are enqueued before the just-preempted process is
 * re-enqueued, matching standard textbook Round Robin behaviour.
 */
public class RoundRobinScheduler implements Scheduler {

    private final List<Process> input;
    private final int quantum;
    private final List<Process> completedOrder = new ArrayList<>();
    private final List<ExecutionSegment> segments = new ArrayList<>();
    private boolean hasRun = false;

    public RoundRobinScheduler(List<Process> processes, int quantum) {
        if (quantum <= 0) throw new IllegalArgumentException("Time quantum must be > 0.");
        this.input = new ArrayList<>(processes);
        for (Process p : this.input) p.setRemainingBurstTime(p.getBurstTime());
        this.quantum = quantum;
    }

    @Override
    public void schedule() {
        List<Process> byArrival = new ArrayList<>(input);
        byArrival.sort(Comparator.comparingInt(Process::getArrivalTime));

        Deque<Process> readyQueue = new ArrayDeque<>();
        int time = 0;
        int pointer = 0; // index into byArrival for processes not yet enqueued
        int n = byArrival.size();

        // Enqueue everything that has already arrived at time 0.
        while (pointer < n && byArrival.get(pointer).getArrivalTime() <= time) {
            readyQueue.add(byArrival.get(pointer));
            pointer++;
        }

        while (!readyQueue.isEmpty() || pointer < n) {
            if (readyQueue.isEmpty()) {
                // CPU idle until the next process arrives.
                time = byArrival.get(pointer).getArrivalTime();
                while (pointer < n && byArrival.get(pointer).getArrivalTime() <= time) {
                    readyQueue.add(byArrival.get(pointer));
                    pointer++;
                }
            }

            Process current = readyQueue.poll();
            if (current.getStartTime() == -1) current.setStartTime(time);

            int runFor = Math.min(quantum, current.getRemainingBurstTime());
            int sliceStart = time;
            time += runFor;
            current.setRemainingBurstTime(current.getRemainingBurstTime() - runFor);
            segments.add(new ExecutionSegment(current.getPid(), sliceStart, time));

            // Enqueue any processes that arrived DURING this slice, before re-queueing current.
            while (pointer < n && byArrival.get(pointer).getArrivalTime() <= time) {
                readyQueue.add(byArrival.get(pointer));
                pointer++;
            }

            if (current.getRemainingBurstTime() > 0) {
                readyQueue.add(current); // goes to the back of the line
            } else {
                current.setCompletionTime(time);
                current.setTurnaroundTime(current.getCompletionTime() - current.getArrivalTime());
                current.setWaitingTime(current.getTurnaroundTime() - current.getBurstTime());
                completedOrder.add(current);
            }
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
        return "Round Robin (Quantum = " + quantum + ")";
    }

    private void ensureRun() {
        if (!hasRun) throw new IllegalStateException("schedule() must be called before reading results.");
    }
}
