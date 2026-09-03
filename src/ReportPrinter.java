import java.util.List;

/**
 * Renders scheduling results as a clean, aligned table in the console.
 * Kept separate from Scheduler so presentation logic never mixes with
 * scheduling logic (Single Responsibility Principle).
 */
public class ReportPrinter {

    private static final String ROW_FORMAT = "| %-8s | %-8s | %-6s | %-9s| %-10s | %-8s | %-11s |%n";
    private static final String DIVIDER =
        "+----------+----------+--------+---------+------------+----------+-------------+";

    public static void printReport(Scheduler scheduler) {
        List<Process> processes = scheduler.getProcesses();

        System.out.println();
        System.out.println("Algorithm: " + scheduler.getAlgorithmName());
        System.out.println(DIVIDER);
        System.out.printf(ROW_FORMAT, "PID", "Arrival", "Burst", "Priority", "Completion", "Waiting", "Turnaround");
        System.out.println(DIVIDER);

        for (Process p : processes) {
            System.out.printf(ROW_FORMAT,
                p.getPid(),
                p.getArrivalTime(),
                p.getBurstTime(),
                p.getPriority(),
                p.getCompletionTime(),
                p.getWaitingTime(),
                p.getTurnaroundTime());
        }
        System.out.println(DIVIDER);
        System.out.printf("Average Waiting Time    : %.2f%n", scheduler.getAverageWaitingTime());
        System.out.printf("Average Turnaround Time : %.2f%n", scheduler.getAverageTurnaroundTime());
        System.out.println();
    }
}
