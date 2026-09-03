import java.util.ArrayList;
import java.util.List;

/**
 * Common contract for any CPU scheduling algorithm.
 * Keeping this as an interface makes the project easy to extend with
 * new algorithms without touching existing code (Open/Closed Principle).
 * Implemented by: FCFSScheduler, SJFScheduler, SRTFScheduler,
 * PriorityScheduler, PriorityPreemptiveScheduler, RoundRobinScheduler.
 */
public interface Scheduler {

    /** Runs the scheduling algorithm on the given processes and fills in their results. */
    void schedule();

    /** @return the processes with results populated (order = completion order for display). */
    List<Process> getProcesses();

    double getAverageWaitingTime();

    double getAverageTurnaroundTime();

    /** A short label identifying the algorithm, e.g. "First Come First Serve (FCFS)". */
    String getAlgorithmName();

    /**
     * @return the ordered list of CPU execution slices for the Gantt chart.
     * Non-preemptive algorithms get a sensible default here (one segment
     * per process, built from start/completion time). Preemptive
     * algorithms (SRTF, Priority-Preemptive, Round Robin) override this
     * with the actual slice-by-slice execution order.
     */
    default List<ExecutionSegment> getGanttSegments() {
        List<ExecutionSegment> segments = new ArrayList<>();
        for (Process p : getProcesses()) {
            segments.add(new ExecutionSegment(p.getPid(), p.getStartTime(), p.getCompletionTime()));
        }
        return segments;
    }
}
