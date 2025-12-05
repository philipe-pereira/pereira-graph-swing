package br.com.pereiraeng.graph.swing.m;

import java.awt.geom.Point2D;

import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.swing.interfaces.WL;

public abstract class AbstractVertexRendererM implements VertexRendererM {

	private Vertex vertex;

	public AbstractVertexRendererM(Vertex vertex) {
		this.vertex = vertex;
	}

	@Override
	public Vertex getVertex() {
		return vertex;
	}

	@Override
	public String toString() {
		return this.vertex.toString();
	}

	// --------------------- GRID ---------------------

	protected WL wl;

	protected Point2D.Float loc = new Point2D.Float();

	@Override
	public void setWL(WL wl) {
		this.wl = wl;
	}

	@Override
	public void setLoc(float x, float y) {
		loc.setLocation(x, y);
	}

	@Override
	public Point2D.Float getLoc() {
		return loc;
	}

	@Override
	public Point2D.Float getMin() {
		return loc;
	}

	@Override
	public Point2D.Float getMax() {
		return loc;
	}

	@Override
	public void setDrawable(boolean drawable) {
	}

	@Override
	public boolean wasDrawn() {
		return true;
	}

	@Override
	public boolean isDrawable() {
		return true;
	}
}
