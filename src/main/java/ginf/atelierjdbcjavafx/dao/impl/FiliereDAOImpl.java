package ginf.atelierjdbcjavafx.dao.impl;


import ginf.atelierjdbcjavafx.dao.FiliereDAO;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Filiere;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FiliereDAOImpl implements FiliereDAO {

    @Override
    public List<Filiere> findAllWithNbEleves() throws SQLException {
        String sql = """
            SELECT f.id, f.code, f.nom, f.description, COUNT(e.id) AS nb
            FROM filiere f
            LEFT JOIN eleve e ON e.filiere_id = f.id
            GROUP BY f.id, f.code, f.nom, f.description
            ORDER BY f.id DESC
        """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Filiere> out = new ArrayList<>();
            while (rs.next()) {
                Filiere f = new Filiere(
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("nom"),
                        rs.getString("description")
                );
                f.setNbEleves(rs.getInt("nb"));
                out.add(f);
            }
            return out;
        }
    }

    @Override
    public void insert(Filiere f) throws SQLException {
        String sql = "INSERT INTO filiere(code, nom, description) VALUES(?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getCode());
            ps.setString(2, f.getNom());
            ps.setString(3, f.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Filiere f) throws SQLException {
        String sql = "UPDATE filiere SET code=?, nom=?, description=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, f.getCode());
            ps.setString(2, f.getNom());
            ps.setString(3, f.getDescription());
            ps.setLong(4, f.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long filiereId) throws SQLException {
        // Règle: suppression interdite si filière contient des élèves
        String check = "SELECT COUNT(*) FROM eleve WHERE filiere_id=?";
        String del = "DELETE FROM filiere WHERE id=?";
        try (Connection cn = DBConnection.getConnection()) {
            try (PreparedStatement ps = cn.prepareStatement(check)) {
                ps.setLong(1, filiereId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new SQLException("Suppression interdite : la filière contient des élèves.");
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement(del)) {
                ps.setLong(1, filiereId);
                ps.executeUpdate();
            }
        }
    }

    @Override
    public List<Cours> findCoursForFiliere(long filiereId) throws SQLException {
        String sql = """
            SELECT c.id, c.code, c.intitule
            FROM cours c
            JOIN filiere_cours fc ON fc.cours_id = c.id
            WHERE fc.filiere_id = ?
            ORDER BY c.code
        """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cours> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Cours(rs.getLong("id"), rs.getString("code"), rs.getString("intitule")));
                }
                return out;
            }
        }
    }

    @Override
    public void setCoursForFiliere(long filiereId, List<Long> coursIds) throws SQLException {
        // Transaction : reset + insert
        String del = "DELETE FROM filiere_cours WHERE filiere_id=?";
        String ins = "INSERT INTO filiere_cours(filiere_id, cours_id) VALUES(?,?)";
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(del)) {
                    ps.setLong(1, filiereId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(ins)) {
                    for (Long cid : coursIds) {
                        ps.setLong(1, filiereId);
                        ps.setLong(2, cid);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }
}

