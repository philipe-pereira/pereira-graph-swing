package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.graph.Edge;

/**
 * Classe abstrata dos objetos gráfico que desenham as arestas de um grafo numa
 * grade
 * 
 * @author Philipe PEREIRA
 *
 */
public abstract class AbstractEdgeRenderer implements EdgeRenderer {

	/**
	 * Aresta a ser desenhada
	 */
	protected Edge edge;

	/**
	 * Construtor do objeto gráfico que desenha a aresta de um grafo numa grade
	 * 
	 * @param edge aresta a ser desenhada
	 */
	public AbstractEdgeRenderer(Edge edge) {
		this.edge = edge;
	}

	@Override
	public Edge getEdge() {
		return edge;
	}

	@Override
	public String toString() {
		return this.edge.toString();
	}

	@Override
	public boolean equals(Object anObject) {
		if (anObject instanceof AbstractEdgeRenderer) {
			AbstractEdgeRenderer aer = (AbstractEdgeRenderer) anObject;
			return aer.getEdge().equals(this.getEdge());
		} else
			return false;
	}
}
