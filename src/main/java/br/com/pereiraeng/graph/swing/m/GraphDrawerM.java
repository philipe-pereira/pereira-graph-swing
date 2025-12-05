package br.com.pereiraeng.graph.swing.m;

import java.awt.Color;
import java.util.Collection;

import br.com.pereiraeng.graph.swing.AbstractGraphDrawerM;
import br.com.pereiraeng.graph.swing.EdgeRendererM;

/**
 * Classe do objeto gráfico de uma tela sobre a qual é desenhado um grafo. As
 * arestas podem-se ser posicionadas em qualquer ponto da tela, sua posição
 * sendo convertida a partir de uma transformação afim.
 * 
 * @author Philipe PEREIRA
 *
 */
public class GraphDrawerM extends AbstractGraphDrawerM {
	private static final long serialVersionUID = 1L;

	public GraphDrawerM(Color background, int width, int height, boolean opaque) {
		super(background, width, height, opaque, true, true, true);
	}

	@Override
	public void setEdgeRenderer(Collection<? extends EdgeRendererM> ers) {
		// este desenhador não aceita "aresta gráfica"
	}
}
