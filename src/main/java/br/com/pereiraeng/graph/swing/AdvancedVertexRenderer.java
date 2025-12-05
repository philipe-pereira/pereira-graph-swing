package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Graphics2D;

import javax.swing.Icon;

import br.com.pereiraeng.graph.Vertex;

/**
 * <p>
 * Classe dos objetos gráfico que desenham os vértices de um grafo como círculos
 * </p>
 * 
 * <p>
 * Esta implementação já traz algumas facilidades, como por exemplo a
 * possibilidade de destacá-lo {@link #setHighlight(Color) desenhando um ponto
 * colorido no seu interior}, de pintar {@link #setIcon(Icon) um ícone} dentro
 * do círculo, de {@link #setValue(Object) associar o vértice} a um dado valor a
 * ser exibido ou desenhar um {@link #setSelected(boolean) retângulo em volta}.
 * </p>
 * 
 * @author Philipe PEREIRA
 *
 */
public class AdvancedVertexRenderer extends DefaultVertexRenderer {

	public AdvancedVertexRenderer(Vertex vertex) {
		super(vertex);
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

		// recalcular...
		int x0 = getX() * grade.getWidth(), y0 = getY() * grade.getHeight();

		// destaque: círculo preto dentro
		if (highlight != null) {
			g.setColor(highlight);
			g.fillOval(x0 - HL, y0 - HL, 2 * HL, 2 * HL);
		}

		// seleção: retângulo vermelho
		if (selected) {
			g.setColor(Color.RED);
			g.drawRect(x0 - RECT, y0 - RECT, 2 * RECT, 2 * RECT);
		}

		// ícone
		if (icon != null)
			icon.paintIcon(null, g, x0, y0);

		if (value != null) { // nome
			g.setColor(new Color(34, 177, 76));
			g.drawString(value.toString(), x0 + 10, y0 + 10);
		}
	}
}