import java.util.*;

public class Resource {
    private String name;
    private List<Allocation> allocations;

    public Resource(String name) {
        this.name = name;
        this.allocations = new ArrayList<>();
    }

    public String getName() { return name; }
    public List<Allocation> getAllocations() { return allocations; }

    public void addAllocation(Allocation alloc) {
        allocations.add(alloc);
    }

    // Get all tasks assigned to this resource
    public Set<Task> getAssignedTasks() {
        Set<Task> tasks = new HashSet<>();
        for (Allocation alloc : allocations) {
            tasks.add(alloc.getTask());
        }
        return tasks;
    }

    // Calculate total effort in hours (allocation % * task duration)
    public double getTotalEffortInHours() {
        double total = 0.0;
        for (Allocation alloc : allocations) {
            long taskHours = alloc.getTask().getDurationInHours();
            total += ((alloc.getLoadPercentage() / 100.0) * taskHours);
        }
        return total;
    }

    @Override
    public String toString() {
        return name;
    }
}