package gestio.enquestes.domini.models.clustering;

import java.util.Arrays;

/**
 * Representa el centroide (punt representatiu calculat) d'un cluster.
 * 
 * Un centroide és un punt que no correspon a cap individu real, sinó que
 * es calcula com a mitjana aritmètica dels vectors dels membres del cluster.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Centroide implements IClusterRepresentant {
    
    private double[] coordenades;
    
    /**
     * Constructor que crea un centroide amb les coordenades especificades.
     * 
     * @param coordenades Array amb les coordenades del centroide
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
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Centroide other = (Centroide) obj;
        return Arrays.equals(coordenades, other.coordenades);
    }
    
    @Override
    public Integer getIndexIndividu() {
        // Un centroide no correspon a cap individu real
        return null;
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(coordenades);
    }
}
