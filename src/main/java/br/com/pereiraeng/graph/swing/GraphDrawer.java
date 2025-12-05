package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.util.Collection;

import br.com.pereiraeng.math.Scale2DiOff;

/**
 * Classe do objeto gráfico padrão que desenha grafos
 * 
 * @author Philipe PEREIRA
 *
 */
public class GraphDrawer extends AbstractGraphDrawer {
	private static final long serialVersionUID = 1L;

	public GraphDrawer(Color background, int dx, int dy, boolean opaque, Scale2DiOff grade) {
		super(background, dx, dy, opaque, grade);
	}

	@Override
	public void setEdgeRenderer(Collection<? extends EdgeRenderer> ers) {
		// este desenhador não aceita "aresta gráfica"
	}
}
