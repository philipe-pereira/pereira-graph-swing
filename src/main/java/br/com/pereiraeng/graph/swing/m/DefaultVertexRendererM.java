package br.com.pereiraeng.graph.swing.m;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.swing.LeafOM;

public class DefaultVertexRendererM extends AbstractVertexRendererM {

	public DefaultVertexRendererM(Vertex vertex) {
		super(vertex);
	}

	@Override
	public void drawObject(Graphics2D g) {
		Point p = LeafOM.getTranformedPoint(loc.x, loc.y, wl);
		g.setColor(Color.BLUE);
		g.fillOval(p.x - 8, p.y - 8, 16, 16);
		g.setColor(Color.BLACK);
		g.drawOval(p.x - 8, p.y - 8, 16, 16);
		g.drawString(toString(), p.x, p.y);
	}

	@Override
	public boolean isOn(int x, int y) {
		return getClickableArea().contains(x, y);
	}

	@Override
	public Area getClickableArea() {
		Point p = LeafOM.getTranformedPoint(loc.x, loc.y, wl);
		Ellipse2D.Float rect = new Ellipse2D.Float(p.x - 8, p.y - 8, 16, 16);
		return new Area(rect);
	}
}
