package com.example.taskmate.data;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\b\u0004\bg\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\'J\b\u0010\u0006\u001a\u00020\u0003H\'J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH\'J\u000e\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000bH\'J\u0016\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u0006\u0010\b\u001a\u00020\tH\'J\u0010\u0010\r\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u0010\u0010\u000e\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\'\u00a8\u0006\u000f"}, d2 = {"Lcom/example/taskmate/data/TaskDao;", "", "delete", "", "task", "Lcom/example/taskmate/data/Task;", "deleteAll", "deleteByUser", "email", "", "getAll", "", "getByUser", "insert", "update", "app_debug"})
@androidx.room.Dao()
public abstract interface TaskDao {
    
    @androidx.room.Query(value = "SELECT * FROM tasks WHERE userEmail = :email ORDER BY isDone ASC, id DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.example.taskmate.data.Task> getByUser(@org.jetbrains.annotations.NotNull()
    java.lang.String email);
    
    @androidx.room.Query(value = "SELECT * FROM tasks ORDER BY isDone ASC, id DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.example.taskmate.data.Task> getAll();
    
    @androidx.room.Insert()
    public abstract void insert(@org.jetbrains.annotations.NotNull()
    com.example.taskmate.data.Task task);
    
    @androidx.room.Update()
    public abstract void update(@org.jetbrains.annotations.NotNull()
    com.example.taskmate.data.Task task);
    
    @androidx.room.Delete()
    public abstract void delete(@org.jetbrains.annotations.NotNull()
    com.example.taskmate.data.Task task);
    
    @androidx.room.Query(value = "DELETE FROM tasks")
    public abstract void deleteAll();
    
    @androidx.room.Query(value = "DELETE FROM tasks WHERE userEmail = :email")
    public abstract void deleteByUser(@org.jetbrains.annotations.NotNull()
    java.lang.String email);
}