package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import br.com.pereiraeng.graph.Edge;
import br.com.pereiraeng.graph.GraphElement;
import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.math.Scale2Di;
import br.com.pereiraeng.swing.LeafOG;
import br.com.pereiraeng.swing.interfaces.Click;

public abstract class AbstractGraphDrawer extends LeafOG<VertexRenderer> implements KeyListener {
	private static final long serialVersionUID = -5973069418250174281L;

	protected Map<Vertex, VertexRenderer> vertexes;

	/**
	 * Objetos rederizados das arestas. Se for <code>null</code>, este objeto
	 * gráfico desenha as arestas como simples linhas (eventualmente em paralelo, se
	 * houver mais uma aresta ligando dois vértices) sobre as coisa não se pode
	 * clicar
	 */
	protected Map<Edge, EdgeRenderer> edges;

	protected Collection<VertexesSet> vss;

	public AbstractGraphDrawer(Color background, int dx, int dy, boolean opaque, Scale2Di grade) {
		super(background, dx, dy, opaque, grade);
		addKeyListener(this);
	}

	// vértices

	protected void createVertexesMap() {
		if (hasGraph())
			vertexes.clear();
		else {
			vertexes = new HashMap<>();
			edges = null;
			vss = null;
		}
	}

	public boolean hasGraph() {
		return vertexes != null;
	}

	@Override
	public Collection<VertexRenderer> getList() {
		return hasGraph() ? vertexes.values() : null;
	}

	@Override
	protected Collection<Click> getClickList() {
		Collection<Click> out = super.getClickList();
		if (edges != null)
			out.addAll(edges.values());
		return out;
	}

	public Collection<Vertex> getGraph() {
		return hasGraph() ? vertexes.keySet() : null;
	}

	public VertexRenderer getVertexRenderer(Vertex v) {
		return hasGraph() ? vertexes.get(v) : null;
	}

	/**
	 * <p>
	 * Função que estabelece a forma de o grafo ser desenhado
	 * </p>
	 * <p>
	 * Note que a função poderia ser chamada de <code>setVertexRenderer</code>, mas
	 * o nome utilizado já implicita o fato de que o grafo será desenhado ainda que
	 * não {@link #setEdgeRenderer(Collection) se defina o renderizador das arestas}
	 * (neste caso, será utilizado o renderizador padrão: {@link DefaultEdgeRenderer
	 * uma linha unindo as coordenadas de cada vértice}).
	 * <p>
	 * 
	 * @param vrs
	 *            renderizadores dos vértices
	 */
	public void setGraph(Collection<? extends VertexRenderer> vrs) {
		if (vrs == null ? true : vrs.size() == 0)
			return;
		createVertexesMap();
		for (VertexRenderer vr : vrs)
			vertexes.put(vr.getVertex(), vr);
		repaint();
	}

	// arestas

	protected void createEdgesMap() {
		if (hasEdgeRenderers())
			edges.clear();
		else
			edges = new HashMap<>();
	}

	public boolean hasEdgeRenderers() {
		return edges != null;
	}

	/**
	 * <p>
	 * Função que estabelece a forma como as arestas serão desenhadas
	 * </p>
	 * <p>
	 * Se o argumento for <code>null</code>, será utilizado o renderizador padrão:
	 * {@link DefaultEdgeRenderer uma linha unindo as coordenadas de cada vértice}.
	 * </p>
	 * 
	 * @param ers
	 *            renderizadores das arestas
	 */
	public void setEdgeRenderer(Collection<? extends EdgeRenderer> ers) {
		if (ers != null ? ers.size() != 0 : false) {
			createEdgesMap();
			for (EdgeRenderer er : ers)
				edges.put(er.getEdge(), er);
			repaint();
		} else
			edges = null;
	}

	public Collection<EdgeRenderer> getEdgeRenderers() {
		return hasEdgeRenderers() ? edges.values() : null;
	}

	public EdgeRenderer getEdgeRenderer(Edge e) {
		return hasEdgeRenderers() ? edges.get(e) : null;
	}

	// full graph

	public Set<GraphElement> getAllGraph() {
		Set<GraphElement> out = new HashSet<>();
		if (hasGraph())
			out.addAll(this.vertexes.keySet());
		if (hasEdgeRenderers())
			out.addAll(this.edges.keySet());
		return out;
	}

	public GRender getRenderer(GraphElement ge) {
		if (hasGraph() && ge instanceof Vertex)
			return this.vertexes.get(ge);
		if (hasEdgeRenderers() && ge instanceof Edge)
			return this.edges.get(ge);
		return null;
	}

	// conjunto de vértices

	public boolean hasVertexesSets() {
		return vss != null;
	}

	public void setVertexesSets(Collection<VertexesSet> vss) {
		this.vss = vss;
		repaint();
	}

	public VertexesSet getVertexesSet(String vertexSet) {
		VertexesSet vs0 = null;
		for (VertexesSet vs : vss) {
			String s = vs.toString();
			if (vertexSet.equals(s)) {
				vs0 = vs;
				break;
			}
		}
		return vs0;
	}

	public void addVertexSet(VertexesSet vs) {
		if (hasVertexesSets())
			this.vss.add(vs);
	}

	public void clearVertexSet() {
		this.vss = null;
	}

	public Collection<VertexesSet> getVertexesSets() {
		return vss;
	}

	public void removeVertexSet(VertexesSet current) {
		if (hasVertexesSets())
			this.vss.remove(current);
	}

	// ------- apaga tudo --------

	/**
	 * Função que apaga todos os renderizadores (de arestas e vértices) do objeto
	 * gráfico
	 */
	public void clear() {
		vertexes = null;
		setEdgeRenderer(null);
		clearVertexSet();
	}

	// ------- FORE E BACK GROUND --------

	protected PrintData pd;

	@Override
	protected void drawBackground(Graphics2D g) {
		// alterar a fonte tanto para arestas quanto para vértices
		g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

		// arestas - background
		if (hasGraph()) { // ANTECIPA AS INFORMAÇÕES
			Collection<VertexRenderer> vgs = getList();
			if (!sent)
				setDrawInfo(vgs);

			// arestas - background
			if (edges == null) // se não houver renderizador...
				drawDefaultEdge(g, vgs, true);
			else
				for (EdgeRenderer e : edges.values()) {
					e.setBackground(true);
					e.setGrade(scale);
					e.setPrintData(pd);
					e.drawObject(g);
				}

			// vértices - background
			for (VertexRenderer vg : vgs)
				drawVertexBackground(g, vg.getVertex(), vg);
		}
	}

	@Override
	protected void drawForeground(Graphics2D g) {
		// grupo de vértices
		if (hasVertexesSets()) {
			for (VertexesSet vs : vss) {
				vs.setGrade(super.scale);
				vs.drawObject(g);
			}
		}

		if (hasGraph()) {
			Collection<VertexRenderer> vgs = getList();
			// arestas - foreground
			if (hasEdgeRenderers()) // se não houver renderizador...
				for (EdgeRenderer e : edges.values()) {
					e.setBackground(false);
					e.drawObject(g);
				}
			else
				drawDefaultEdge(g, vgs, false);

			// vértices - foreground
			for (VertexRenderer vg : vgs)
				drawVertexForeground(g, vg.getVertex(), vg);
		}
	}

	// ---------------------- EDGES FORE E BACK ----------------------

	private void drawDefaultEdge(Graphics2D g, Collection<VertexRenderer> vgs, boolean background) {
		Set<Edge> already = new HashSet<>();
		for (VertexRenderer vg : vgs) {
			Vertex v1 = vg.getVertex();

			Set<? extends Edge> es = v1.getEdges();

			HashMap<Vertex, Integer> to = new HashMap<>();
			for (Edge e : es) {
				if (!already.contains(e)) {
					// se ele já não foi desenhado
					Vertex v2 = e.getOpposite(v1);
					VertexRenderer vg2 = getVertexRenderer(v2);

					if (vg2 != null) {
						Integer pos = to.get(v2);
						if (pos == null)
							pos = 0;
						if (background)
							DefaultEdgeRenderer.drawEdgeBackground(g, e, vg, vg2, scale, pos);
						else
							DefaultEdgeRenderer.drawEdgeForeground(g, e, vg, vg2, scale, pos);
						to.put(v2, pos + 1);
					}
				}
			}
			already.addAll(es);
		}
	}

	// ---------------------- VERTEXES FORE E BACK ----------------------
	//

	protected void drawVertexBackground(Graphics2D g, Vertex v, VertexRenderer vg) {
	}

	protected void drawVertexForeground(Graphics2D g, Vertex v, VertexRenderer vg) {
	}

	// ---------------------- DRAG N' DROP ----------------------

	protected transient boolean dragable = true;

	@Override
	protected boolean isDragable() {
		return dragable;
	}

	// ------------------- LISTENER ------------------------

	@Override
	public void mouseClicked(MouseEvent e) {
		super.mouseClicked(e);
		// solicitar o foco eventos do teclado
		super.requestFocus();
	}

	@Override
	public void keyPressed(KeyEvent event) {
	}

	@Override
	public void keyReleased(KeyEvent event) {
	}

	@Override
	public void keyTyped(KeyEvent event) {
		char c = event.getKeyChar();
		switch (c) {
		case '+':
			setGrade(1.25f);
			break;
		case '-':
			setGrade(.8f);
			break;
		}
	}

	// ============================= AUXILIAR ==============================

	public static Collection<VertexRenderer> compose(Map<Vertex, Vertex> drawer2new, AbstractGraphDrawer drawer) {
		Collection<VertexRenderer> out = new HashSet<>();
		for (Entry<Vertex, Vertex> e : drawer2new.entrySet()) {
			VertexRenderer vg = drawer.getVertexRenderer(e.getKey());
			AdvancedVertexRenderer dvg = new AdvancedVertexRenderer(e.getValue());
			dvg.setPosition(vg.getX(), vg.getY());
			out.add(dvg);
		}
		return out;
	}
}
