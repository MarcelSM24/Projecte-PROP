package gestio.enquestes.domini.models;

import java.util.*;

public class Administrador extends Usuari {

    //Atributs
    private String codiAdmin;
    private int enquestesCreades;
    private int enquestesActives;
    private List<Enquesta> enquestes;

    //Constructor
    public Administrador(String idUsuari, String nom, String email, String password, String codiAdmin) {
        super(idUsuari, nom, email, password);
        this.codiAdmin = codiAdmin;
        this.enquestesCreades = 0;
        this.enquestesActives = 0;
        this.enquestes = new ArrayList<>();
    }

    //Getters i setters
    public String getCodiAdmin() {return codiAdmin;}
    public void setCodiAdmin(String codiAdmin) {this.codiAdmin = codiAdmin;}

    public int getEnquestesCreades() {return enquestesCreades;}
    public void incrementarEnquestesCreades() {this.enquestesCreades++;}

    public int getEnquestesActives() {return enquestesActives;}
    public void incrementarEnquestesActives() {this.enquestesActives++;}
    public void decrementarEnquestesActives() {this.enquestesActives--;}

    public List<Enquesta> getEnquestes() {return enquestes;}
    public void afegirEnquesta(Enquesta enquesta) {this.enquestes.add(enquesta);}
}
