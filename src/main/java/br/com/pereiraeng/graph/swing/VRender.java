package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.graph.Vertex;

/**
 * Interface das classes dos objetos gráficos que desenham os vértices de um grafo
 * 
 * @author Philipe PEREIRA
 *
 */
public interface VRender extends GRender {

	/**
	 * Função que retorna o vértice associado a este objeto gráfico
	 * 
	 * @return vértice associado
	 */
	public Vertex getVertex();

}
