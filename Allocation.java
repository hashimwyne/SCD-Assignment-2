public class Allocation {
    private Task task;
    private int loadPercentage; // 0-100

    public Allocation(Task task, int loadPercentage) {
        this.task = task;
        this.loadPercentage = loadPercentage;
    }

    public Task getTask() { return task; }
    public int getLoadPercentage() { return loadPercentage; }
}