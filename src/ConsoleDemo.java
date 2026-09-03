import java.util.List;

/**
 * Console demonstration running every implemented scheduling algorithm
 * on the same sample process set, for quick terminal-only comparison
 * (no GUI dependencies).
 */
public class ConsoleDemo {
    public static void main(String[] args) {
        run(new FCFSScheduler(sample()));
        run(new SJFScheduler(sample()));
        run(new SRTFScheduler(sample()));
        run(new PriorityScheduler(sample()));
        run(new PriorityPreemptiveScheduler(sample()));
        run(new RoundRobinScheduler(sample(), 2));
    }

    // arrival, burst, priority (lower number = higher priority)
    private static List<Process> sample() {
        return List.of(
            new Process("P1", 0, 5, 3),
            new Process("P2", 1, 3, 1),
            new Process("P3", 2, 8, 4),
            new Process("P4", 3, 6, 2)
        );
    }

    private static void run(Scheduler scheduler) {
        scheduler.schedule();
        ReportPrinter.printReport(scheduler);
    }
}
