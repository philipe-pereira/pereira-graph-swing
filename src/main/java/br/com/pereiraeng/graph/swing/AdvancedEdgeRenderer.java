package br.com.pereiraeng.graph.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import javax.swing.Icon;

import br.com.pereiraeng.graph.Edge;

/**
 * <p>
 * Classe abstrata dos objetos gráfico que desenham as arestas de um grafo como
 * uma linha unindo dois vértices
 * </p>
 * 
 * <p>
 * Esta implementação já traz algumas facilidades, como por exemplo a
 * possibilidade de pintar {@link #setIcon(Icon) um ícone} sobre a linha, trocar
 * a {@link #setHighlight(Color) cor da linha} de modo a destacá-la, de
 * {@link #setValue(Object) associar a aresta} a um dado valor a ser exibido ou
 * desenhar um {@link #setSelected(boolean) retângulo em volta}.
 * </p>
 * 
 * @author Philipe PEREIRA
 *
 */
public class AdvancedEdgeRenderer extends DefaultEdgeRenderer {

	public AdvancedEdgeRenderer(Edge edge, VertexRenderer vertex, VertexRenderer vg1, VertexRenderer vg2) {
		super(edge, vg1, vg2, 0);
	}

	private Icon icon;

	public void setIcon(Icon icon) {
		this.icon = icon;
	}

	private boolean selected;

	public void setSelected(boolean selected) {
		this.selected = selected;
	}

	private Color highlight = null;

	public void setHighlight(Color highlight) {
		this.highlight = highlight;
	}

	private Object value = null;

	public void setValue(Object value) {
		this.value = value;
	}

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		// desenhar fluxo
		int x1 = super.vg1.getX() * super.grade.getWidth(), y1 = super.vg1.getY() * super.grade.getHeight();
		int x2 = super.vg2.getX() * super.grade.getWidth(), y2 = super.vg2.getY() * super.grade.getHeight();

		// destaque
		if (highlight != null) {
			BasicStroke bs0 = (BasicStroke) g.getStroke();
			Color c0 = g.getColor();

			g.setStroke(new BasicStroke(3f));
			g.setColor(highlight);
			g.drawLine(x1, y1, x2, y2);

			g.setStroke(bs0);
			g.setColor(c0);
		}

		// seleção: retângulo vermelho
		if (selected) {
			// TODO
		}

		// ícone
		if (icon != null)
			icon.paintIcon(null, g, x1, y1);

		if (value != null) { // nome
			g.setColor(new Color(34, 177, 76));
			g.drawString(value.toString(), x1 + 10, y1 + 10);
		}
	}
}