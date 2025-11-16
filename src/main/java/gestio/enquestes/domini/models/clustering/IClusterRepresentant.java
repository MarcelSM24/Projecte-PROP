package gestio.enquestes.domini.models.clustering;

/**
 * Interfície que representa un punt de referència per a un cluster.
 * 
 * Un representant pot ser:
 * - Un Centroide: punt calculat com a mitjana dels membres
 * - Un Medoid: individu real seleccionat com a representant
 * 
 * @author Marcel Sanz Magnusson
 */
public interface IClusterRepresentant {
    
    /**
     * Retorna les coordenades del representant.
     * 
     * @return Còpia de l'array de coordenades
     */
    double[] getCoordenades();
    
    /**
     * Retorna la dimensió del representant (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    int getDimensio();
    
    /**
     * Retorna l'índex de l'individu si el representant és un medoid.
     * Retorna null si el representant és un centroide (no correspon a cap individu real).
     * 
     * @return Índex de l'individu o null si no aplica
     */
    Integer getIndexIndividu();
    
    /**
     * Actualitza les coordenades del representant.
     * 
     * @param novesCoordenades Noves coordenades
     */
    void setCoordenades(double[] novesCoordenades);
}

