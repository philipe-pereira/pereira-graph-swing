package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import br.com.pereiraeng.graph.Edge;
import br.com.pereiraeng.graph.GraphElement;
import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.graph.swing.m.VertexRendererM;
import br.com.pereiraeng.swing.LeafOM;
import br.com.pereiraeng.swing.interfaces.Click;
import br.com.pereiraeng.swing.interfaces.DesM;
import br.com.pereiraeng.swing.interfaces.WL;

/**
 * Classe abstrata do objeto gráfico de uma tela sobre a qual é desenhado um
 * grafo. As arestas podem-se ser posicionadas em qualquer ponto da tela, sua
 * posição sendo convertida a partir de uma transformação afim.
 * 
 * @author Philipe PEREIRA
 *
 */
public abstract class AbstractGraphDrawerM extends LeafOM<VertexRendererM> {
	private static final long serialVersionUID = -5973069418250174281L;

	protected Map<Vertex, VertexRendererM> vertexes;

	/**
	 * Objetos rederizados das arestas. Se for <code>null</code>, este objeto
	 * gráfico desenha as arestas como simples linhas (eventualmente em paralelo, se
	 * houver mais uma aresta ligando dois vértices) sobre as coisa não se pode
	 * clicar
	 */
	protected Map<Edge, EdgeRendererM> edges;

	public AbstractGraphDrawerM(Color background, int width, int height, boolean opaque, boolean translation,
			boolean proportional, boolean zoomable) {
		super(background, width, height, opaque, translation, proportional, zoomable);
		addKeyListener(this);
	}

	// vértices

	protected void createVertexesMap() {
		if (hasGraph())
			vertexes.clear();
		else {
			vertexes = new HashMap<>();
			edges = null;
		}
	}

	public boolean hasGraph() {
		return vertexes != null;
	}

	@Override
	public Collection<VertexRendererM> getList() {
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

	public VertexRendererM getVertexRenderer(Vertex v) {
		return hasGraph() ? vertexes.get(v) : null;
	}

	public VertexRendererM removeVertexRenderer(Vertex v) {
		return hasGraph() ? vertexes.remove(v) : null;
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
	 * @param vrs renderizadores dos vértices
	 */
	public void setGraph(Collection<? extends VertexRendererM> vrs) {
		if (vrs == null ? true : vrs.size() == 0)
			return;
		createVertexesMap();
		for (VertexRendererM vr : vrs)
			vertexes.put(vr.getVertex(), vr);
		super.calculateView(null);
	}

	public void putVertexRenderer(VertexRendererM vr) {
		if (vr == null)
			return;
		if (!hasGraph())
			createVertexesMap();
		vertexes.put(vr.getVertex(), vr);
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
	 * @param ers renderizadores das arestas
	 */
	public void setEdgeRenderer(Collection<? extends EdgeRendererM> ers) {
		if (ers != null ? ers.size() != 0 : false) {
			createEdgesMap();
			for (EdgeRendererM er : ers)
				edges.put(er.getEdge(), er);
			repaint();
		} else
			edges = null;
	}

	public void putEdgeRenderer(EdgeRendererM er) {
		if (er == null)
			return;
		if (!hasEdgeRenderers())
			createEdgesMap();
		edges.put(er.getEdge(), er);
	}

	public Collection<EdgeRendererM> getEdgeRenderers() {
		return hasEdgeRenderers() ? edges.values() : null;
	}

	public EdgeRendererM getEdgeRenderer(Edge e) {
		return hasEdgeRenderers() ? edges.get(e) : null;
	}

	public EdgeRendererM removeEdgeRenderer(Edge e) {
		return hasEdgeRenderers() ? edges.remove(e) : null;
	}

	// relações entre arestas e vértices

	/**
	 * Função que retorna todos os renderizadores das arestas que parte do vértice
	 * de um dado renderizador de vértice
	 * 
	 * @param vrm renderizador de vértice
	 * @return renderizadores das arestas que partem do vértice
	 */
	public Collection<EdgeRendererM> getEdgeRenderer(VertexRendererM vrm) {
		if (hasEdgeRenderers()) {
			HashSet<EdgeRendererM> out = new HashSet<>();
			Vertex v = vrm.getVertex();
			Set<? extends Edge> es = v.getEdges();
			if (es == null)
				return null;
			for (Edge e : es) {
				EdgeRendererM erm = this.edges.get(e);
				if (erm != null)
					out.add(erm);
			}
			return out;
		} else
			return null;
	}

	public VertexRendererM getOther(EdgeRendererM cbrr, VertexRendererM vrm0) {
		Edge e = cbrr.getEdge();
		Vertex v = vrm0.getVertex();
		if (e == null || v == null)
			return null;
		Vertex vo = e.getOpposite(v);
		if (vo != null)
			return this.getVertexRenderer(vo);
		else
			return null;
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

	// ------- apaga tudo --------

	/**
	 * Função que apaga todos os renderizadores (de arestas e vértices) do objeto
	 * gráfico
	 */
	public void clear() {
		vertexes = null;
		setEdgeRenderer(null);
	}

	// --------- LIMITES DO ZOOM ---------

	@Override
	protected float getMinDx() {
		return Float.MIN_VALUE;
	}

	@Override
	protected float getMaxDx() {
		return Float.MAX_VALUE;
	}

	// --------- DRAG N' DROP ---------

	protected transient boolean dragable = true;

	@Override
	protected boolean isDragable() {
		return dragable;
	}

	@Override
	protected void setDragPostion(Click c, int x, int y) {
		Point2D.Float pf = getInversePoint(x, y, this);
		((VertexRendererM) c).setLoc(pf.x, pf.y);
	}

	// ------- FORE E BACK GROUND --------

	private Collection<? extends DesM> bgis;

	public void setBackgroundItems(Collection<? extends DesM> bgis) {
		this.bgis = bgis;
	}

	@Override
	protected void drawBackground(Graphics2D g, WL wl) {

		// alterar a fonte tanto para arestas quanto para vértices
		g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

		// arestas - background
		if (hasGraph()) { // ANTECIPA AS INFORMAÇÕES
			Collection<VertexRendererM> vgs = getList();
			if (!sent)
				setDrawInfo(vgs);

			// arestas - background
			if (edges == null) // se não houver renderizador...
				drawDefaultEdge(g, wl, vgs, true);
			else
				for (EdgeRendererM e : edges.values()) {
					e.setBackground(true);
					e.setWL(wl);
					e.drawObject(g);
				}

			// vértices - background
			for (VertexRendererM vg : vgs)
				drawVertexBackground(g, wl, vg.getVertex(), vg);
		}

		if (bgis != null) {
			for (DesM d : bgis) {
				d.setWL(wl);
				d.drawObject(g);
			}
		}
	}

	@Override
	protected void drawForeground(Graphics2D g, WL wl) {
		if (hasGraph()) {
			Collection<VertexRendererM> vgs = getList();
			// arestas - foreground
			if (hasEdgeRenderers()) // se nÃ£o houver renderizador...
				for (EdgeRendererM e : edges.values()) {
					e.setBackground(false);
//					e.setWL(wl);
					e.drawObject(g);
				}
			else
				drawDefaultEdge(g, wl, vgs, false);

			// vértices - foreground
			for (VertexRendererM vg : vgs)
				drawVertexForeground(g, wl, vg.getVertex(), vg);
		}
	}

	// ---------------------- EDGES FORE E BACK ----------------------

	private void drawDefaultEdge(Graphics2D g, WL wl, Collection<VertexRendererM> vgs, boolean background) {
		HashSet<Edge> already = new HashSet<>();
		for (VertexRendererM vg : vgs) {
			Vertex v1 = vg.getVertex();

			Set<? extends Edge> es = v1.getEdges();

			HashMap<Vertex, Integer> to = new HashMap<>();
			for (Edge e : es) {
				if (!already.contains(e)) {
					// se ele já não foi desenhado
					Vertex v2 = e.getOpposite(v1);
					VertexRendererM vg2 = getVertexRenderer(v2);

					if (vg2 != null) {
						Integer pos = to.get(v2);
						if (pos == null)
							pos = 0;
						if (background)
							drawEdgeBackground(g, wl, e, vg, vg2, pos);
						else
							drawEdgeForeground(g, wl, e, vg, vg2, pos);
						to.put(v2, pos + 1);
					}
				}
			}
			already.addAll(es);
		}
	}

	protected static void drawEdgeBackground(Graphics2D g, WL wl, Edge e, VertexRendererM vg1, VertexRendererM vg2,
			int pos) {
		Point2D.Float loc1 = vg1.getLoc();
		Point p1 = LeafOM.getTranformedPoint(loc1.x, loc1.y, wl);

		Point2D.Float loc2 = vg2.getLoc();
		Point p2 = LeafOM.getTranformedPoint(loc2.x, loc2.y, wl);

		g.setColor(Color.WHITE);
		g.drawLine(p1.x, p1.y, p2.x, p2.y);
	}

	private static final Color EDGE_TEXT = new Color(0, 162, 232);

	protected static final int INTER_EDGE = 15;

	protected static void drawEdgeForeground(Graphics2D g, WL wl, Edge e, VertexRendererM vg1, VertexRendererM vg2,
			int pos) {
		Point2D.Float loc1 = vg1.getLoc();
		Point p1 = LeafOM.getTranformedPoint(loc1.x, loc1.y, wl);

		Point2D.Float loc2 = vg2.getLoc();
		Point p2 = LeafOM.getTranformedPoint(loc2.x, loc2.y, wl);

		g.setColor(EDGE_TEXT);
		g.drawString(e.toString(), (int) (.5 * (p1.x + p2.x)), (int) (.5 * (p1.y + p2.y) + pos * INTER_EDGE));
	}

	// ---------------------- VERTEXES FORE E BACK ----------------------

	protected void drawVertexBackground(Graphics2D g, WL wl, Vertex v, VertexRendererM vg) {
	}

	protected void drawVertexForeground(Graphics2D g, WL wl, Vertex v, VertexRendererM vg) {
	}

}
