package br.com.pereiraeng.graph.swing;

import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.math.Scale2DiOff;

/**
 * Classe abstrata dos objetos gráfico que desenham os vértices de um grafo numa
 * grade
 * 
 * @author Philipe PEREIRA
 *
 */
public abstract class AbstractVertexRenderer implements VertexRenderer {

	/**
	 * Vértice a ser desenhado
	 */
	protected Vertex vertex;

	/**
	 * Construtor do objeto gráfico que desenha o vértice de um grafo numa grade
	 * 
	 * @param vertex vértice a ser desenhado
	 */
	public AbstractVertexRenderer(Vertex vertex) {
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

	@Override
	public boolean equals(Object anObject) {
		if (anObject instanceof AbstractVertexRenderer) {
			AbstractVertexRenderer avr = (AbstractVertexRenderer) anObject;
			return avr.getVertex().equals(this.getVertex());
		} else
			return false;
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
}
