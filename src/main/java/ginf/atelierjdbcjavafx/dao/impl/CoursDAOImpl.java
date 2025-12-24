package ginf.atelierjdbcjavafx.dao.impl;


import ginf.atelierjdbcjavafx.dao.CoursDAO;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAOImpl implements CoursDAO {

    @Override
    public List<Cours> findAll() throws SQLException {
        String sql = "SELECT id, code, intitule FROM cours ORDER BY id DESC";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cours> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Cours(rs.getLong("id"), rs.getString("code"), rs.getString("intitule")));
            }
            return out;
        }
    }

    @Override
    public void insert(Cours c) throws SQLException {
        String sql = "INSERT INTO cours(code, intitule) VALUES(?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getIntitule());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Cours c) throws SQLException {
        String sql = "UPDATE cours SET code=?, intitule=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getIntitule());
            ps.setLong(3, c.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long coursId) throws SQLException {
        // FK cascade gère tables d’association
        String sql = "DELETE FROM cours WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, coursId);
            ps.executeUpdate();
        }
    }
}

