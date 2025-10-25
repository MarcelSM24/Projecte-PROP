package gestio.enquestes.domini.models.clustering;

import java.util.Arrays;

/**
 * Representa el centroide (punt representatiu) d'un cluster.
 * 
 * El centroide és un vector que representa el "centre" d'un cluster,
 * calculat com la mitjana (o moda/mediana segons el tipus de variable)
 * de tots els vectors del cluster.
 */
public class Centroide {
    
    private double[] coordenades;
    
    /**
     * Constructor que crea un centroide amb les coordenades especificades.
     * 
     * @param coordenades Array amb les coordenades del centroide
     * @throws IllegalArgumentException si coordenades és null o buit
     */
    public Centroide(double[] coordenades) {
        if (coordenades == null || coordenades.length == 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser null o buides");
        }
        this.coordenades = Arrays.copyOf(coordenades, coordenades.length);
    }
    
    /**
     * Retorna les coordenades del centroide.
     * 
     * @return Còpia de l'array de coordenades
     */
    public double[] getCoordenades() {
        return Arrays.copyOf(coordenades, coordenades.length);
    }
    
    /**
     * Retorna la dimensió del centroide (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    public int getDimensio() {
        return coordenades.length;
    }
    
    /**
     * Actualitza les coordenades del centroide.
     * 
     * @param novesCoordenades Noves coordenades
     * @throws IllegalArgumentException si les coordenades són null o buides,
     *         o si la dimensió no coincideix amb la dimensió actual
     */
    public void setCoordenades(double[] novesCoordenades) {
        if (novesCoordenades == null || novesCoordenades.length == 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser null o buides");
        }
        if (novesCoordenades.length != coordenades.length) {
            throw new IllegalArgumentException(
                "La dimensió de les noves coordenades (" + novesCoordenades.length + 
                ") no coincideix amb la dimensió actual (" + coordenades.length + ")"
            );
        }
        this.coordenades = Arrays.copyOf(novesCoordenades, novesCoordenades.length);
    }
    
    @Override
    public String toString() {
        return "Centroide" + Arrays.toString(coordenades);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Centroide other = (Centroide) obj;
        return Arrays.equals(coordenades, other.coordenades);
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(coordenades);
    }
}
