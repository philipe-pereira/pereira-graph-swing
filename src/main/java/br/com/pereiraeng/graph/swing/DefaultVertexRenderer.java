package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

import br.com.pereiraeng.graph.Vertex;

/**
 * <p>
 * Classe dos objetos gráfico que desenham os vértices de um grafo como círculos
 * </p>
 * 
 * <p>
 * Esta implementação já traz algumas facilidades, como por exemplo a
 * possibilidade de trocar a {@link #setColor(Color) cor interna do nó} e de
 * {@link #setSmall(boolean) mudar o tamanho do círculo} por um menor.
 * </p>
 * 
 * @author Philipe PEREIRA
 *
 */
public class DefaultVertexRenderer extends AbstractVertexRenderer {

	public DefaultVertexRenderer(Vertex vertex) {
		super(vertex);
	}

	private transient Point xy = new Point(1, 1);

	@Override
	public void setPosition(int x, int y) {
		xy.setLocation(x, y);
	}

	@Override
	public int getX() {
		return (int) (xy.getX() - super.grade.getX());
	}

	@Override
	public int getY() {
		return (int) (xy.getY() - super.grade.getY());
	}

	@Override
	public void setIndex(int i) {
		// não utilizado (somente uma posição, #xy)
	}

	@Override
	public Point getLocation() {
		return xy;
	}

	private Color inner = null;

	public void setColor(Color inner) {
		this.inner = inner;
	}

	private boolean small = false;

	public void setSmall(boolean small) {
		this.small = small;
	}

	/**
	 * node circle
	 */
	protected static final int RADIUS = 20;

	/**
	 * selection rectangle
	 */
	protected static final int RECT = 30;

	/**
	 * highlight radius
	 */
	protected static final int HL = 10;

	@Override
	public void drawObject(Graphics2D g) {
		int x0 = getX() * grade.getWidth(), y0 = getY() * grade.getHeight();

		int r = small ? RADIUS / 2 : RADIUS;
		int d = small ? RADIUS : 2 * RADIUS;

		// preenchimento
		g.setColor(inner != null ? inner : Color.WHITE);
		g.fillOval(x0 - r, y0 - r, d, d);

		// círculo
		g.setColor(Color.BLACK);
		g.drawOval(x0 - r, y0 - r, d, d);
	}

	@Override
	public void setDrawable(boolean drawable) {
	}

	@Override
	public boolean isDrawable() {
		return true;
	}

	@Override
	public boolean isOn(int x, int y) {
		return getClickableArea().contains(x, y);
	}

	@Override
	public Area getClickableArea() {
		if (this.grade != null) {
			int x0 = getX() * this.grade.getWidth();
			int y0 = getY() * this.grade.getHeight();

			int r = small ? RADIUS / 2 : RADIUS;
			int d = small ? RADIUS : 2 * RADIUS;

			return new Area(new Ellipse2D.Float(x0 - r, y0 - r, d, d));
		} else
			return new Area();
	}
}
