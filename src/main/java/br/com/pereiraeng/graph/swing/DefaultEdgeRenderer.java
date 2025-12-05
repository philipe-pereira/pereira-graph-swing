package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

import br.com.pereiraeng.graph.Edge;
import br.com.pereiraeng.math.Scale2DiOff;

/**
 * Classe abstrata dos objetos gráfico que desenham as arestas de um grafo como
 * uma linha unindo dois vértices
 * 
 * @author Philipe PEREIRA
 *
 */
public class DefaultEdgeRenderer extends AbstractEdgeRenderer {

	protected VertexRenderer vg1;

	protected VertexRenderer vg2;

	protected int pos;

	public DefaultEdgeRenderer(Edge edge, VertexRenderer vg1, VertexRenderer vg2, int pos) {
		super(edge);
		this.vg1 = vg1;
		this.vg2 = vg2;
		this.setPos(pos);
	}

	public void setPos(int pos) {
		this.pos = pos;
	}

	@Override
	public void setPosition(int x, int y) {
	}

	@Override
	public int getX() {
		return -1;
	}

	@Override
	public int getY() {
		return -1;
	}

	@Override
	public Point getLocation() {
		return null;
	}

	protected Scale2DiOff grade;

	@Override
	public void setGrade(Scale2DiOff grade) {
		this.grade = grade;
	}

	protected transient boolean background;

	@Override
	public void setBackground(boolean background) {
		this.background = background;
	}

	@Override
	public void setPrintData(PrintData pd) {
	}

	@Override
	public void drawObject(Graphics2D g) {
		if (background)
			drawEdgeBackground(g, getEdge(), vg1, vg2, this.grade, pos);
		else
			drawEdgeForeground(g, getEdge(), vg1, vg2, this.grade, pos);
	}

	private static final Color EDGE_TEXT = new Color(0, 162, 232);

	protected static final int INTER_EDGE = 15;

	public static void drawEdgeBackground(Graphics2D g, Edge e, VertexRenderer vg1, VertexRenderer vg2,
			Scale2DiOff grade, int pos) {
		vg1.setIndex(0);
		vg2.setIndex(0);
		int x1 = vg1.getX() * grade.getWidth(), y1 = vg1.getY() * grade.getHeight(), x2 = vg2.getX() * grade.getWidth(),
				y2 = vg2.getY() * grade.getHeight();
		g.setColor(Color.BLACK);
		g.drawLine(x1, y1, x2, y2);
	}

	public static void drawEdgeForeground(Graphics2D g, Edge e, VertexRenderer vg1, VertexRenderer vg2,
			Scale2DiOff grade, int pos) {
		vg1.setIndex(0);
		vg2.setIndex(0);
		int x1 = vg1.getX() * grade.getWidth(), y1 = vg1.getY() * grade.getHeight(), x2 = vg2.getX() * grade.getWidth(),
				y2 = vg2.getY() * grade.getHeight();
		g.setColor(EDGE_TEXT);
		g.drawString(e.toString(), (int) (.5 * (x1 + x2)), (int) (.5 * (y1 + y2) + pos * INTER_EDGE));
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
		Point xy0 = vg1.getLocation();
		Point xy1 = vg2.getLocation();

		int dx = xy1.x - xy0.x, dy = xy1.y - xy0.y;

		// corredor com 4 pixels de largura entre os dois nós ligados
		int comp = (int) Math.hypot(dx, dy);
		Rectangle2D.Float rect = new Rectangle2D.Float(-comp / 2, -2, comp, 4);

		AffineTransform at = new AffineTransform();
		at.translate(xy0.x + dx / 2, xy0.y + dy / 2);
		at.rotate(Math.atan2(dy, dx));

		Area a = new Area(rect);
		a = a.createTransformedArea(at);
		return a;
	}
}
