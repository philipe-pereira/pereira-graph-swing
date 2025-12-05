package br.com.pereiraeng.graph.swing.m;

import java.awt.geom.Point2D;

import br.com.pereiraeng.graph.swing.VRender;
import br.com.pereiraeng.swing.interfaces.DesM;

/**
 * Interface das classes dos objetos gráficos que desenham os vértices de um
 * grafo numa dada posição livre na tela
 * 
 * @author Philipe PEREIRA
 *
 */
public interface VertexRendererM extends VRender, DesM {

	/**
	 * Função que estabelece as coordenadas do objeto gráfico do vértice do grafo
	 * 
	 * @param x abscissa
	 * @param y ordenada
	 */
	public void setLoc(float x, float y);

	/**
	 * Função que retorna as coordenadas do objeto gráfico do vértice do grafo
	 * 
	 * @return coordenadas do objeto gráfico do vértice do grafo
	 */
	public Point2D.Float getLoc();
}
