package ginf.atelierjdbcjavafx.dao;


import ginf.atelierjdbcjavafx.model.Student;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> findByFormation(String formationId) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, name, moyenne, formation_id FROM Student WHERE formation_id = ?";

        Connection cnx = DBConnection.getInstance().getConnection();
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, formationId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                list.add(new Student(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getDouble("moyenne"),
                        rs.getString("formation_id")
                ));
            }
        }
        return list;
    }

    public void save(Student s) throws SQLException {
        // Validation côté application
        if (s.getMoyenne() < 0 || s.getMoyenne() > 20) {
            throw new IllegalArgumentException("La moyenne doit être comprise entre 0 et 20.");
        }

        String sql = "INSERT INTO Student (id, name, moyenne, formation_id) VALUES (?, ?, ?, ?)";

        Connection cnx = DBConnection.getInstance().getConnection();
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, s.getId());
            pst.setString(2, s.getName());
            pst.setDouble(3, s.getMoyenne());
            pst.setString(4, s.getFormationId());
            pst.executeUpdate();
        }
    }
    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM Student WHERE id = ?";

        Connection cnx = DBConnection.getInstance().getConnection();
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, id);
            pst.executeUpdate();
        }
    }

    public void update(Student s) throws SQLException {
        // Toujours vérifier la moyenne
        if (s.getMoyenne() < 0 || s.getMoyenne() > 20) {
            throw new IllegalArgumentException("La moyenne doit être comprise entre 0 et 20.");
        }

        String sql = "UPDATE Student SET name = ?, moyenne = ?, formation_id = ? WHERE id = ?";

        Connection cnx = DBConnection.getInstance().getConnection();
        try (PreparedStatement pst = cnx.prepareStatement(sql)) {
            pst.setString(1, s.getName());
            pst.setDouble(2, s.getMoyenne());
            pst.setString(3, s.getFormationId());
            pst.setString(4, s.getId());
            pst.executeUpdate();
        }
    }

}
