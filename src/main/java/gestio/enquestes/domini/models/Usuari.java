package gestio.enquestes.domini.models;

public abstract class Usuari {

    //atributs
    private String idUsuari;
    private String nom;
    private String email;
    private String password;

    //constructor
    public Usuari(String idUsuari, String nom, String email, String password) {
        this.idUsuari = idUsuari;
        this.nom = nom;
        this.email = email;
        this.password = password;
    }

    //getters i setters
    public String getIdUsuari() {return idUsuari;}
    public void setIdUsuari(String idUsuari) {this.idUsuari = idUsuari;}

    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}

}
