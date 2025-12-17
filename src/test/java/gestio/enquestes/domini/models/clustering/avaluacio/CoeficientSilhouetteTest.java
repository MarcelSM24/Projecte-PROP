package gestio.enquestes.domini.models.clustering.avaluacio;

import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

public class CoeficientSilhouetteTest {

    @Test
    public void avaluar_KIsOne_ReturnsZero() {
        // Arrange
        Clustering clusteringMock = mock(Clustering.class);
        List<Cluster> clusters = new ArrayList<>();
        clusters.add(mock(Cluster.class)); // Add 1 cluster

        when(clusteringMock.getClusters()).thenReturn(clusters);
        when(clusteringMock.getNumIndividus()).thenReturn(10); // Some number

        CoeficientSilhouette silhouette = new CoeficientSilhouette();

        // Act
        double result = silhouette.avaluar(clusteringMock);

        // Assert
        assertEquals(0.0, result, 0.0001);
    }
}
