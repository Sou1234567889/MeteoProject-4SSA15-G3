package esprit.tn.prefrance.entities;

import java.util.Date;

public class Favori {

    private String id;
    private String idUtilisateur;
    private String idVille;
    private Date dateAjout;

    public Favori() {
    }

    public Favori(String id, String idUtilisateur, String idVille, Date dateAjout) {
        this.id = id;
        this.idUtilisateur = idUtilisateur;
        this.idVille = idVille;
        this.dateAjout = dateAjout;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(String idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getIdVille() {
        return idVille;
    }

    public void setIdVille(String idVille) {
        this.idVille = idVille;
    }

    public Date getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(Date dateAjout) {
        this.dateAjout = dateAjout;
    }
}
