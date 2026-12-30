package esprit.tn.prefrance.entities;

public class Parametre {

    private String id;
    private String idUtilisateur;
    private String nom;
    private String valeur;

    public Parametre() {
    }

    public Parametre(String id, String idUtilisateur, String nom, String valeur) {
        this.id = id;
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.valeur = valeur;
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getValeur() {
        return valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }
}
