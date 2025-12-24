package ginf.atelierjdbcjavafx.dao.impl;

import ginf.atelierjdbcjavafx.dao.EleveDAO;
import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Eleve;
import ginf.atelierjdbcjavafx.model.StatutEleve;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EleveDAOImpl implements EleveDAO {

    @Override
    public List<Eleve> findAllJoinFiliere() throws SQLException {
        String sql = """
            SELECT e.id, e.matricule, e.nom, e.prenom, e.email, e.statut, e.filiere_id,
                   f.code AS f_code, f.nom AS f_nom
            FROM eleve e
            JOIN filiere f ON f.id = e.filiere_id
            ORDER BY e.id DESC
        """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Eleve> out = new ArrayList<>();
            while (rs.next()) {
                Eleve e = new Eleve();
                e.setId(rs.getLong("id"));
                e.setMatricule(rs.getString("matricule"));
                e.setNom(rs.getString("nom"));
                e.setPrenom(rs.getString("prenom"));
                e.setEmail(rs.getString("email"));
                e.setStatut(StatutEleve.valueOf(rs.getString("statut")));
                e.setFiliereId(rs.getLong("filiere_id"));
                e.setFiliereCode(rs.getString("f_code"));
                e.setFiliereNom(rs.getString("f_nom"));
                out.add(e);
            }
            return out;
        }
    }
    @Override
    public List<Eleve> findAll() {
        String sql = "SELECT * FROM eleve ORDER BY nom, prenom";
        List<Eleve> list = new ArrayList<>();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Eleve e = new Eleve();
                e.setId(rs.getLong("id"));
                e.setMatricule(rs.getString("matricule"));
                e.setNom(rs.getString("nom"));
                e.setPrenom(rs.getString("prenom"));
                e.setEmail(rs.getString("email"));
                e.setStatut(StatutEleve.valueOf(rs.getString("statut")));
                e.setFiliereId(rs.getLong("filiere_id"));

                list.add(e);
            }
            return list;

        } catch (SQLException ex) {
            throw new RuntimeException("Erreur chargement élèves", ex);
        }
    }

    @Override
    public void insert(Eleve e) throws SQLException {
        String sql = "INSERT INTO eleve(matricule, nom, prenom, email, statut, filiere_id) VALUES(?,?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getStatut().name());
            ps.setLong(6, e.getFiliereId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getLong(1));
            }
        }
    }

    @Override
    public void update(Eleve e) throws SQLException {
        String sql = """
            UPDATE eleve
            SET matricule=?, nom=?, prenom=?, email=?, statut=?, filiere_id=?
            WHERE id=?
        """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getStatut().name());
            ps.setLong(6, e.getFiliereId());
            ps.setLong(7, e.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long eleveId) throws SQLException {
        String sql = "DELETE FROM eleve WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, eleveId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Cours> findCoursInscrits(long eleveId) throws SQLException {
        String sql = """
            SELECT c.id, c.code, c.intitule
            FROM cours c
            JOIN eleve_cours ec ON ec.cours_id = c.id
            WHERE ec.eleve_id=?
            ORDER BY c.code
        """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, eleveId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cours> out = new ArrayList<>();
                while (rs.next()) out.add(new Cours(rs.getLong("id"), rs.getString("code"), rs.getString("intitule")));
                return out;
            }
        }
    }

    @Override
    public void inscrireCoursTransactionnel(long eleveId, List<Long> coursIds) throws SQLException {
        // Règle bonus: élève suspendu ne peut pas être inscrit
        // Règle: élève ne suit que cours de sa filière
        // Règle: transaction obligatoire

        String getEleve = "SELECT filiere_id, statut FROM eleve WHERE id=?";
        String checkCoursInFiliere = """
            SELECT COUNT(*) 
            FROM filiere_cours 
            WHERE filiere_id=? AND cours_id=?
        """;
        String delOld = "DELETE FROM eleve_cours WHERE eleve_id=?";
        String ins = "INSERT INTO eleve_cours(eleve_id, cours_id) VALUES(?,?)";

        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                long filiereId;
                String statut;
                try (PreparedStatement ps = cn.prepareStatement(getEleve)) {
                    ps.setLong(1, eleveId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Élève introuvable.");
                        filiereId = rs.getLong("filiere_id");
                        statut = rs.getString("statut");
                    }
                }
                if ("SUSPENDU".equalsIgnoreCase(statut)) {
                    throw new SQLException("Inscription interdite : élève SUSPENDU.");
                }

                // Vérifier chaque cours appartient à la filière (JOIN/association)
                try (PreparedStatement psCheck = cn.prepareStatement(checkCoursInFiliere)) {
                    for (Long cid : coursIds) {
                        psCheck.setLong(1, filiereId);
                        psCheck.setLong(2, cid);
                        try (ResultSet rs = psCheck.executeQuery()) {
                            rs.next();
                            if (rs.getInt(1) == 0) {
                                throw new SQLException("Cours non proposé par la filière de l'élève (cours_id=" + cid + ").");
                            }
                        }
                    }
                }

                // Reset + insert en transaction
                try (PreparedStatement ps = cn.prepareStatement(delOld)) {
                    ps.setLong(1, eleveId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement(ins)) {
                    for (Long cid : coursIds) {
                        ps.setLong(1, eleveId);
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

