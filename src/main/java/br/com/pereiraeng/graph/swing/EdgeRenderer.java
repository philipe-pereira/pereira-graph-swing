package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.swing.interfaces.DesG;

/**
 * Interface das classes dos objetos gráfico que desenham as arestas de um grafo
 * numa grade
 * 
 * @author Philipe PEREIRA
 *
 */
public interface EdgeRenderer extends ERender, DesG {

	/**
	 * Função que envia para a aresta informações acerca do que será impresso
	 * 
	 * @param pd interface dos objetos contendo dados para serem exibidos na aresta
	 */
	public void setPrintData(PrintData pd);
}
