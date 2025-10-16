import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Project {
    private Map<Integer, Task> tasks;
    private List<Resource> resources;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd+HHmm");

    public Project() {
        this.tasks = new HashMap<>();
        this.resources = new ArrayList<>();
    }

    // --- File loading and parsing ---
    public void loadTasks(String filename) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filename));
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");
            if (parts.length < 4) throw new IllegalArgumentException("Invalid task line: " + line);

            int id = Integer.parseInt(parts[0].trim());
            String title = parts[1].trim();
            LocalDateTime start = LocalDateTime.parse(parts[2].trim(), dateFormatter);
            LocalDateTime end = LocalDateTime.parse(parts[3].trim(), dateFormatter);

            List<Integer> depIds = new ArrayList<>();
            for (int i = 4; i < parts.length; i++) {
                String dep = parts[i].trim();
                if (!dep.isEmpty()) depIds.add(Integer.parseInt(dep));
            }
            Task t = new Task(id, title, start, end, depIds);
            if (tasks.containsKey(id)) throw new IllegalArgumentException("Duplicate Task ID: " + id);
            tasks.put(id, t);
        }
        // Link dependencies
        for (Task t : tasks.values()) {
            t.linkDependencies(tasks);
        }
    }

    public void loadResources(String filename) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filename));
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(",");
            String resName = parts[0].trim();
            Resource res = new Resource(resName);

            for (int i = 1; i < parts.length; i++) {
                String allocStr = parts[i].trim();
                if (allocStr.isEmpty()) continue;
                String[] allocParts = allocStr.split(":");
                if (allocParts.length != 2) continue;
                try {
                    int taskId = Integer.parseInt(allocParts[0].trim());
                    int percent = Integer.parseInt(allocParts[1].trim());
                    Task t = tasks.get(taskId);
                    if (t == null) {
                        System.err.printf("Resource %s assigned to unknown task %d (ignored)\n", resName, taskId);
                        continue; // skip invalid allocation
                    }
                    if (percent < 0 || percent > 100) {
                        System.err.printf("Invalid load percentage for resource %s on task %d: %d (ignored)\n", resName, taskId, percent);
                        continue;
                    }
                    res.addAllocation(new Allocation(t, percent));
                } catch (NumberFormatException e) {
                    System.err.printf("Malformed allocation for resource %s: %s (ignored)\n", resName, allocStr);
                }
            }
            resources.add(res);
        }
    }

    public Collection<Task> getTasks() { return tasks.values(); }
    public List<Resource> getResources() { return resources; }

    // --- Functionality ---

    // (i) Project completion time and duration
    public LocalDateTime getProjectStartTime() {
        return tasks.values().stream().map(Task::getStartTime).min(LocalDateTime::compareTo).orElse(null);
    }

    public LocalDateTime getProjectEndTime() {
        return tasks.values().stream().map(Task::getEndTime).max(LocalDateTime::compareTo).orElse(null);
    }

    public long getProjectDurationInHours() {
        LocalDateTime start = getProjectStartTime();
        LocalDateTime end = getProjectEndTime();
        if (start == null || end == null) return 0;
        return Duration.between(start, end).toHours();
    }

    // (ii) Overlapping tasks
    public List<Task> getOverlappingTasks() {
        List<Task> overlaps = new ArrayList<>();
        for (Task t : tasks.values()) {
            if (t.hasOverlapWithDependencies()) overlaps.add(t);
        }
        return overlaps;
    }

    // (iii) Resources for a specific task
    public List<Resource> getTeamForTask(int taskId) {
        List<Resource> team = new ArrayList<>();
        Task t = tasks.get(taskId);
        if (t == null) return team;
        for (Resource r : resources) {
            for (Allocation a : r.getAllocations()) {
                if (a.getTask().getId() == taskId) team.add(r);
            }
        }
        return team;
    }

    // (iv) Total effort per resource
    public Map<Resource, Double> getEffortByResource() {
        Map<Resource, Double> effortMap = new HashMap<>();
        for (Resource r : resources) {
            effortMap.put(r, r.getTotalEffortInHours());
        }
        return effortMap;
    }

    // Add inside your Project class:
    public Task getTaskById(int id) {
        return tasks.get(id);
    }

    public void addTask(Task t) {
        if (tasks.containsKey(t.getId())) {
            throw new IllegalArgumentException("Task ID already exists: " + t.getId());
        }
        tasks.put(t.getId(), t);
        t.linkDependencies(tasks);
    }
}