/**
 * Represents one contiguous slice of CPU time assigned to a process.
 *
 * Non-preemptive algorithms (FCFS, SJF, Priority) produce exactly one
 * segment per process. Preemptive algorithms (SRTF, Priority-Preemptive,
 * Round Robin) can produce several segments for the same process, which
 * is why the Gantt chart is driven by a list of segments rather than
 * directly by the process list.
 */
public class ExecutionSegment {
    private final String pid;
    private final int start;
    private final int end;

    public ExecutionSegment(String pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public String getPid() { return pid; }
    public int getStart() { return start; }
    public int getEnd() { return end; }
    public int getDuration() { return end - start; }

    @Override
    public String toString() {
        return pid + " [" + start + " -> " + end + "]";
    }
}
