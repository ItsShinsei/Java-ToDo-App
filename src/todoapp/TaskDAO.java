package todoapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    public List<Task> getAllTasks() {                                           //load all task
        List<Task> tasks = new ArrayList<>();   
        String sql = "SELECT * FROM tasks";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getBoolean("is_completed")
                ));
            }

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return tasks;
    } 

    public void addTask(String title, String description) {                     //create new task
        if (title == null || title.trim().isEmpty()) return;

        String sql = "INSERT INTO tasks (title, description, is_completed) VALUES (?, ?, false)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title.trim());
            stmt.setString(2, description != null ? description : "");
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void updateTask(int id, String title, String description) {          //edit task title or description
        String sql = "UPDATE tasks SET title=?, description=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setInt(3, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void toggleTaskStatus(int id, boolean status) {                      //mark task as finished or unfinished
        String sql = "UPDATE tasks SET is_completed=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void deleteTask(int id) {                                            //delete task 
        String sql = "DELETE FROM tasks WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}