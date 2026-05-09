package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.Emprunt;
import projet.Adherent;
import projet.Bibliothecaire;
import util.SingletonConnection;

public class Empruntdao {
    private Connection connection;

    public Empruntdao() throws SQLException {
        this.connection = SingletonConnection.getInstance();
    }

    public void enregistrerEmprunt(Emprunt e) throws SQLException {
        String query = "INSERT INTO EMPRUNT (idPret, datePret, datefin, ISBN, idAdherent, idBibliothecaire) " +
                       "VALUES (?, ?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, e.getIdPret());
        ps.setDate(2, new java.sql.Date(e.getDatePret().getTime()));
        ps.setDate(3, new java.sql.Date(e.getDatefin().getTime()));
        ps.setInt(4, e.getIsbn());             
        ps.setInt(5, e.getAdherentId());       
        ps.setInt(6, e.getBibliothecaireId()); 
        ps.executeUpdate();
    }

    public void supprimerEmprunt(int idPret) throws SQLException {
        String query = "DELETE FROM EMPRUNT WHERE idPret = ?";
        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, idPret);
        ps.executeUpdate();
    }

    public Emprunt trouverParId(int idPret) throws SQLException {
        String query = "SELECT e.*, " +
                       "p.username AS adherentName, p.motdepasse AS adherentPass, a.age, a.statut, " +
                       "pb.username AS bibName, pb.motdepasse AS bibPass, b.poste " +
                       "FROM EMPRUNT e " +
                       "JOIN ADHERENT a ON e.idAdherent = a.id " +
                       "JOIN PERSONNE p ON a.id = p.id " +
                       "JOIN BIBLIOTHECAIRE b ON e.idBibliothecaire = b.id " +
                       "JOIN PERSONNE pb ON b.id = pb.id " +
                       "WHERE e.idPret = ?";

        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, idPret);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Adherent adherent = new Adherent(
                rs.getInt("idAdherent"),
                rs.getString("adherentName"),
                rs.getString("adherentPass"),
                rs.getInt("age"),
                rs.getString("statut")
            );
            Bibliothecaire bib = new Bibliothecaire(
                rs.getInt("idBibliothecaire"),
                rs.getString("bibName"),
                rs.getString("bibPass"),
                rs.getString("poste")
            );
            return new Emprunt(
                rs.getInt("idPret"),
                rs.getDate("datePret"),
                rs.getDate("datefin"),
                null, 
                adherent,
                bib
            );
        }
        return null;
    }

    public List<Emprunt> listerEmprunts() throws SQLException {
        String query = "SELECT e.*, " +
                       "p.username AS adherentName, p.motdepasse AS adherentPass, a.age, a.statut, " +
                       "pb.username AS bibName, pb.motdepasse AS bibPass, b.poste " +
                       "FROM EMPRUNT e " +
                       "JOIN ADHERENT a ON e.idAdherent = a.id " +
                       "JOIN PERSONNE p ON a.id = p.id " +
                       "JOIN BIBLIOTHECAIRE b ON e.idBibliothecaire = b.id " +
                       "JOIN PERSONNE pb ON b.id = pb.id";

        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<Emprunt> list = new ArrayList<>();

        while (rs.next()) {
            Adherent adherent = new Adherent(
                rs.getInt("idAdherent"),
                rs.getString("adherentName"),
                rs.getString("adherentPass"),
                rs.getInt("age"),
                rs.getString("statut")
            );
            Bibliothecaire bib = new Bibliothecaire(
                rs.getInt("idBibliothecaire"),
                rs.getString("bibName"),
                rs.getString("bibPass"),
                rs.getString("poste")
            );
            list.add(new Emprunt(
                rs.getInt("idPret"),
                rs.getDate("datePret"),
                rs.getDate("datefin"),
                null, 
                adherent,
                bib
            ));
        }
        return list;
    }
}