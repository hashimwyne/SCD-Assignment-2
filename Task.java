import java.time.LocalDateTime;
import java.util.*;

public class Task {
    private int id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Integer> dependencyIds; // For initial parsing
    private List<Task> dependencies;     // For linking after all tasks loaded

    public Task(int id, String title, LocalDateTime startTime, LocalDateTime endTime, List<Integer> dependencyIds) {
        this.id = id;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.dependencyIds = dependencyIds == null ? new ArrayList<>() : dependencyIds;
        this.dependencies = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public List<Integer> getDependencyIds() { return dependencyIds; }
    public List<Task> getDependencies() { return dependencies; }

    public void linkDependencies(Map<Integer, Task> taskMap) {
        dependencies.clear();
        for (Integer depId : dependencyIds) {
            Task depTask = taskMap.get(depId);
            if (depTask != null) dependencies.add(depTask);
        }
    }

    // Returns true if overlaps with any dependency
    public boolean hasOverlapWithDependencies() {
        for (Task dep : dependencies) {
            if (this.startTime.isBefore(dep.endTime) && this.endTime.isAfter(dep.startTime)) {
                return true;
            }
        }
        return false;
    }

    // Returns list of dependencies causing overlap
    public List<Task> getOverlappingDependencies() {
        List<Task> overlaps = new ArrayList<>();
        for (Task dep : dependencies) {
            if (this.startTime.isBefore(dep.endTime) && this.endTime.isAfter(dep.startTime)) {
                overlaps.add(dep);
            }
        }
        return overlaps;
    }

    public long getDurationInHours() {
        return java.time.Duration.between(startTime, endTime).toHours();
    }

    @Override
    public String toString() {
        return String.format("Task[%d, %s]", id, title);
    }
}