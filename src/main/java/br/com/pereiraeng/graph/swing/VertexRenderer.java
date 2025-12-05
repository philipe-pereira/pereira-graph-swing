package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.swing.interfaces.DesG;

/**
 * Interface das classes dos objetos gráficos que desenham os vértices de um
 * grafo numa grade
 * 
 * @author Philipe PEREIRA
 *
 */
public interface VertexRenderer extends VRender, DesG {

	public void setBackground(boolean background);

	/**
	 * Função que permite a multi-localização de arestas (i.e., sua posição é
	 * definida por mais de um ponto)
	 * 
	 * @param i índice do ponto
	 */
	public void setIndex(int i);

}
