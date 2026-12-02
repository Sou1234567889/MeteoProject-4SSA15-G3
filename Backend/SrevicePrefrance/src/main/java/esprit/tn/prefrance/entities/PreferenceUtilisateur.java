package esprit.tn.prefrance.entities;

import esprit.tn.prefrance.enums.Langue;
import esprit.tn.prefrance.enums.UniteTemperature;

public class PreferenceUtilisateur {

    private String id;

    private String idUtilisateur;
    private String idVille;
    private Langue langue;
    private UniteTemperature unites;

    public PreferenceUtilisateur() {
    }

    public PreferenceUtilisateur(String id, String idUtilisateur, String idVille,
                                  Langue langue, UniteTemperature unites) {
        this.id = id;
        this.idUtilisateur = idUtilisateur;
        this.idVille = idVille;
        this.langue = langue;
        this.unites = unites;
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

    public Langue getLangue() {
        return langue;
    }

    public void setLangue(Langue langue) {
        this.langue = langue;
    }

    public UniteTemperature getUnites() {
        return unites;
    }

    public void setUnites(UniteTemperature unites) {
        this.unites = unites;
    }
}
