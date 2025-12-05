package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.graph.Edge;

/**
 * Interface das classes dos objetos gráfico que desenham as arestas de um grafo
 * 
 * @author Philipe PEREIRA
 *
 */
public interface ERender extends GRender {

	/**
	 * Função que retorna a aresta associada a este objeto gráfico
	 * 
	 * @return vértice associado
	 */
	public Edge getEdge();

	public void setBackground(boolean background);

}
