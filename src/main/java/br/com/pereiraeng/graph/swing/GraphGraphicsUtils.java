package br.com.pereiraeng.graph.swing;

import java.awt.Point;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import br.com.pereiraeng.graph.Edge;
import br.com.pereiraeng.graph.EdgeObject;
import br.com.pereiraeng.graph.GraphElement;
import br.com.pereiraeng.graph.GraphPath;
import br.com.pereiraeng.graph.GraphUtils;
import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.graph.VertexObject;
import br.com.pereiraeng.math.Board;
import br.com.pereiraeng.math.Vec;

/**
 * Graph's Graphics utils
 * 
 * @author Philipe PEREIRA
 *
 */
public class GraphGraphicsUtils {

	// ------------------------ DISTRIBUIÇÃO ALEATÓRIA ------------------------

	/**
	 * Função que distribui os vértices de um grafo numa grade, sem que nenhum deles
	 * ocupe o mesmo espaço. Os vértices ocuparão preferencialmente as posições
	 * dadas por outros vértices à ele conectados
	 * 
	 * @param graph conjunto de vértices que define o grafo
	 * @param xmax  tamanho horizontal da grade
	 * @param ymax  tamanho vertical da grade
	 * @param x0    posição horizontal do primeiro vértice, a partir do qual será
	 *              feita a distribuição
	 * @param y0    posição vertical do primeiro vértice, a partir do qual será
	 *              feita a distribuição
	 * @param out   conjunto de vértices que define o grafo, porém estes
	 *              {@link VertexRenderer vértices contém a informação da sua
	 *              localização}
	 */
	public static void distributePositions(Collection<? extends Vertex> graph, int xmax, int ymax, int x0, int y0,
			Collection<? super VertexRenderer> out) {
		Set<Vertex> remaining = null;
		boolean edit = out.size() > 0;
		if (graph != null)
			remaining = new HashSet<Vertex>(graph);
		else {
			if (edit) {
				remaining = new HashSet<Vertex>();
				for (Object o : out)
					remaining.add(((VertexRenderer) o).getVertex());
			} else
				throw new IllegalArgumentException("grafo nulo");
		}

		Board matriz = new Board(xmax, ymax);

		while (remaining.size() > 0) {
			putInTheChart(null, remaining, x0, y0, matriz, edit, out);
			int[] xys = Board.getEmptyPos(matriz);
			x0 = xys[0];
			y0 = xys[1];
		}
	}

	private static void putInTheChart(Vertex v, Set<Vertex> remaining, int x0, int y0, Board matriz, boolean edit,
			Collection<? super VertexRenderer> out) {
		if (v == null) {
			// pegar um vértice qualquer
			if (remaining.size() == 0)
				return;
			else
				v = remaining.iterator().next();
		}

		// novo objeto de vértice gráfico
		VertexRenderer vg = null;
		if (edit) {
			for (Object obj : out) {
				if (((DefaultVertexRenderer) obj).getVertex() == v) {
					vg = (DefaultVertexRenderer) obj;
					break;
				}
			}
		} else
			out.add(vg = new DefaultVertexRenderer(v));
		vg.setPosition(x0, y0);

		// atualiza matriz
		matriz.add(x0, y0);

		// remove do conjunto dos que ainda não foram utilizados
		remaining.remove(v);

		for (Edge e : v.getEdges()) {
			Vertex vN = e.getOpposite(v);
			if (remaining.contains(vN)) {
				int[] xys = matriz.getEmptyPos(x0, y0);
				putInTheChart(vN, remaining, xys[0], xys[1], matriz, edit, out);
			}
		}
	}

	// ------------------------ DISTRIBUIÇÃO ORIENTADA ------------------------

	/**
	 * Função que distribui os vértices de um grafo numa grade, sem que nenhum deles
	 * ocupe o mesmo espaço. Os vértices ocuparão preferencialmente as coordenadas
	 * que forem designadas numa tabela, sendo que se tal lugar estiver ocupado, um
	 * outro lugar vazio nas proximidades lhe será dado.
	 * 
	 * @param graph      conjunto de vértices que define o grafo
	 * @param xmax       tamanho horizontal da grade
	 * @param ymax       tamanho vertical da grade
	 * @param preferable tabela de dispersão que associa para cada vértice suas
	 *                   {@link Point coordenadas}
	 * @param out        conjunto de vértices que define o grafo, porém estes
	 *                   {@link VertexRenderer vértices contém a informação da sua
	 *                   localização}
	 */
	public static void distributePositions(Collection<? extends Vertex> graph, int xmax, int ymax,
			Map<Vertex, Point> preferable, Collection<? super VertexRenderer> out) {
		if (preferable == null)
			distributePositions(graph, xmax, ymax, xmax / 2, ymax / 2, out);

		Set<Vertex> remaining = new HashSet<>(graph);

		Board matriz = new Board(xmax, ymax);

		// cobrir as lacunas da tabela com as coordenadas dos vértices
		// adjacentes
		for (Vertex v : graph)
			if (!preferable.containsKey(v))
				GraphGraphicsUtils.dfsPos(v, v, preferable, null);

		boolean edit = out.size() > 0;

		while (remaining.size() > 0)
			GraphGraphicsUtils.putInTheChart(null, remaining, preferable, matriz, edit, out);
	}

	private static void putInTheChart(Vertex v, Set<Vertex> remaining, Map<Vertex, Point> preferable, Board matriz,
			boolean edit, Collection<? super DefaultVertexRenderer> out) {
		if (v == null) {
			// pegar um vértice qualquer
			if (remaining.size() == 0)
				return;
			else
				v = remaining.iterator().next();
		}

		int x0 = -1, y0 = -1;

		Point p = preferable.get(v);
		if (p == null) {
			// se não for dada uma direção preferencial, sorteia-se uma
			int[] empty = matriz.getEmptyPos();
			x0 = empty[0];
			y0 = empty[1];
		} else {
			if (matriz.contains(p.x, p.y)) {
				// se for dada uma direção preferencial, mas ela estiver ocupada, vê no entorno
				int[] xy = matriz.getEmptyPos(p.x, p.y);
				x0 = xy[0];
				y0 = xy[1];
			} else {
				// se for dada uma direção preferencial que não estiver ocupada, utiliza-se
				x0 = p.x;
				y0 = p.y;
			}
		}

		// novo objeto de vértice gráfico
		DefaultVertexRenderer vg = null;
		if (edit) {
			for (Object obj : out) {
				if (((DefaultVertexRenderer) obj).getVertex() == v) {
					vg = (DefaultVertexRenderer) obj;
					break;
				}
			}
		} else
			out.add(vg = new DefaultVertexRenderer(v));

		vg.setPosition(x0, y0);

		// atualiza matriz
		matriz.add(x0, y0);

		// remove do conjunto dos que ainda não foram utilizados
		remaining.remove(v);

		for (Edge e : v.getEdges()) {
			Vertex vN = e.getOpposite(v);
			if (remaining.contains(vN))
				putInTheChart(vN, remaining, preferable, matriz, edit, out);
		}
	}

	private static boolean dfsPos(Vertex v0, Vertex v, Map<Vertex, Point> vertex2prefPos, Set<Vertex> discovered) {
		if (discovered == null)
			discovered = new LinkedHashSet<>();
		discovered.add(v);

		Set<? extends Edge> edges = v.getEdges();
		for (Edge e : edges) {
			Vertex vo = e.getOpposite(v);

			Point p = vertex2prefPos.get(vo);
			if (p != null) {
				vertex2prefPos.put(v0, p);
				return true;
			} else if (!discovered.contains(vo))
				if (dfsPos(v0, vo, vertex2prefPos, discovered))
					return true;
		}
		return false;
	}

	// ======================= COORDENADAS RETANGULARES =======================

	private static final String SERIE = "S", PARALELO = "P";

	public static Map<Edge, float[]> getPos(Vertex v1, Vertex v2, Set<? extends Edge> forbidden) {
		// RELAÇÃO DE CAMINHOS ENTRE OS DOIS NÓS
		Set<GraphPath> paths = GraphUtils.bfs(new HashSet<>(Arrays.asList(v2)), v1, forbidden);

		Map<Edge, float[]> out = new HashMap<>();
		for (GraphPath p : paths)
			for (Edge e : p)
				out.put(e, new float[] { -1f, -1f, -1f, -1f });

		// MAIORES CAMINHOS
		Set<Edge> mes = new LinkedHashSet<>();
		int size = Integer.MIN_VALUE;
		for (GraphPath p : paths) {
			if (p.size() > size) {
				mes.clear();
				mes.addAll(p);
				size = p.size();
			} else if (p.size() == size)
				mes.addAll(p);
		}

		for (Edge e : mes)
			out.get(e)[2] = 1f;

		// -----------------------------------------

		// RELAÇÃO DE CORTES MÍNIMOS QUE SEPARAM ESTES DOIS NÓS

		Set<Set<Edge>> cuts = GraphUtils.getMinCuts(out.keySet(), paths); // TODO informar o

		// MAIORES CORTES
		mes = new HashSet<>();
		size = Integer.MIN_VALUE;
		for (Set<Edge> c : cuts) {
			if (c.size() > size) {
				mes.clear();
				mes.addAll(c);
				size = c.size();
			} else if (c.size() == size)
				mes.addAll(c);
		}

		for (Edge e : mes)
			out.get(e)[3] = 1f;

		// ---------------------------------------------------------

		// gerar nova lista de elementos do grafo...
		Set<GraphElement> graph = new HashSet<>();
		// ... todas as arestas...
		graph.addAll(out.keySet());
		// ... e os vértices
		graph.add(v1);
		graph.add(v2);
		main: while (true) {
			boolean b = false;
			for (GraphElement g1 : graph) {
				if (g1 instanceof Vertex) {
					Vertex v = (Vertex) g1;
					for (GraphElement g2 : graph) {
						if (g2 instanceof Edge) {
							Edge e = (Edge) g2;
							Vertex vo = e.getOpposite(v);

							b = graph.add(vo);
							if (b)
								continue main;
						}
					}
				}
			}
			if (!b)
				break;
		}

		// ---------------------------------------------------------

		Set<GraphElement> newGraph = GraphUtils.copyGraph(graph);

		Vertex vn1 = null, vn2 = null;
		for (GraphElement g : newGraph) {
			// para cada vértice...
			if (g instanceof Vertex) {
				VertexObject ve0 = (VertexObject) g;
				Vertex vo = (Vertex) ve0.getUserObject();
				if (vo == v1)
					vn1 = ve0;
				if (vo == v2)
					vn2 = ve0;
			}
		}

		main: while (true) {
			// se houver somente os dois terminais e um elemento ligando-os,
			// mission accomplished
			if (newGraph.size() < 4)
				break;

			// procurar se tem elementos em PARALELO e, se houver, associá-los
			for (GraphElement g1 : newGraph) {
				if (g1 instanceof Edge) {
					Edge e1 = (Edge) g1;
					for (GraphElement g2 : newGraph) {
						if (g2 instanceof Edge) {
							Edge e2 = (Edge) g2;
							if (e1 != e2) {
								// se não for a mesma...
								if (isParallel(e1, e2)) {
									// se tem outra aresta em paralelo, criar o
									// equivalente

									VertexObject vo1 = (VertexObject) e1.getOpposite(null);
									VertexObject vo2 = (VertexObject) e1.getOpposite(vo1);

									EdgeObject eo1 = (EdgeObject) e1;
									EdgeObject eo2 = (EdgeObject) e2;

									Object o1 = eo1.getUserObject();
									Object o2 = eo2.getUserObject();

									float[] d1 = null, d2 = null;
									if (o1 instanceof Object[]) {
										Object[] fs = (Object[]) o1;
										d1 = (float[]) fs[1];
									} else
										d1 = out.get(o1);

									if (o2 instanceof Object[]) {
										Object[] fs = (Object[]) o2;
										d2 = (float[]) fs[1];
									} else
										d2 = out.get(o2);

									float wp = Math.max(d1[2], d2[2]);
									if (wp > 0f) {
										if (d1[2] < 0) {
											if (o1 instanceof Object[])
												setEdgesDim(out, (Object[]) o1, wp, true);
											else
												d1[2] = wp;
										} else if (d2[2] < 0) {
											if (o2 instanceof Object[])
												setEdgesDim(out, (Object[]) o2, wp, true);
											else
												d2[2] = wp;
										}
									}
									float hp = d1[3] > 0 && d2[3] > 0 ? d1[3] + d2[3] : -1;

									Object[] dp = new Object[] { PARALELO, new float[] { -1f, -1f, wp, hp }, o1, o2 };
									EdgeObject eo = new EdgeObject(dp, vo1, vo2);

									vo1.remove(e1);
									vo1.remove(e2);
									vo1.add(eo);

									vo2.remove(e1);
									vo2.remove(e2);
									vo2.add(eo);

									newGraph.remove(eo1);
									newGraph.remove(eo2);
									newGraph.add(eo);

									// ao se fazer alguma modificação, recomeçar
									// a análise
									continue main;
								}
							}
						}
					}
				}
			}

			// procurar se tem elementos em SÉRIE e, se houver, associá-los
			for (GraphElement g : newGraph) {
				// para cada nó...
				if (g instanceof Vertex) {
					Vertex ve0 = (Vertex) g;

					if (ve0 != vn1 && ve0 != vn2) {

						Set<? extends Edge> es = ve0.getEdges();
						if (es.size() == 2) {
							// se tem outra aresta em série, criar o equivalente

							Iterator<? extends Edge> it = es.iterator();
							EdgeObject eo1 = (EdgeObject) it.next();
							EdgeObject eo2 = (EdgeObject) it.next();

							Object o1 = eo1.getUserObject();
							Object o2 = eo2.getUserObject();

							float[] d1 = null, d2 = null;
							if (o1 instanceof Object[]) {
								Object[] fs = (Object[]) o1;
								d1 = (float[]) fs[1];
							} else
								d1 = out.get(o1);

							if (o2 instanceof Object[]) {
								Object[] fs = (Object[]) o2;
								d2 = (float[]) fs[1];
							} else
								d2 = out.get(o2);

							VertexObject vo1 = (VertexObject) eo1.getOpposite(ve0);
							VertexObject vo2 = (VertexObject) eo2.getOpposite(ve0);

							float hs = Math.max(d1[3], d2[3]);
							if (hs > 0f) {
								if (d1[3] < 0) {
									if (o1 instanceof Object[])
										setEdgesDim(out, (Object[]) o1, hs, false);
									else
										d1[3] = hs;
								} else if (d2[3] < 0) {
									if (o2 instanceof Object[])
										setEdgesDim(out, (Object[]) o2, hs, false);
									else
										d2[3] = hs;
								}
							}
							float ws = d1[2] > 0 && d2[2] > 0 ? d1[2] + d2[2] : -1;

							Object[] dp = new Object[] { SERIE, new float[] { -1f, -1f, ws, hs }, o1, o2 };
							EdgeObject eo = new EdgeObject(dp, vo1, vo2);

							vo1.remove(eo1);
							vo1.add(eo);

							vo2.remove(eo2);
							vo2.add(eo);

							newGraph.remove(ve0);
							newGraph.remove(eo1);
							newGraph.remove(eo2);
							newGraph.add(eo);

							// ao se fazer alguma modificação, recomeçar a
							// análise
							continue main;
						}
					}
				}
			}
		}

		// Distribuir posições
		EdgeObject eqv = null;
		for (GraphElement g1 : newGraph)
			if (g1 instanceof Edge) {
				eqv = (EdgeObject) g1;
				break;
			}

		setEdgesPos(out, (Object[]) eqv.getUserObject(), v1, 0f, 0f);

		return out;
	}

	private static boolean isParallel(Edge e1, Edge e2) {
		Vertex ve11 = e1.getOpposite(null);
		Vertex ve21 = e1.getOpposite(ve11);

		Vertex ve12 = e2.getOpposite(null);
		Vertex ve22 = e2.getOpposite(ve12);

		return Vec.equalBinary(ve11, ve21, ve12, ve22);
	}

	private static void setEdgesDim(Map<Edge, float[]> edge2dim, Object[] eo, float dim, boolean serie) {
		float de = dim / countEdges(eo, serie);
		setEdgesDim(eo, edge2dim, de, serie);
	}

	private static int countEdges(Object[] eo, boolean serie) {
		Object o1 = eo[2];
		Object o2 = eo[3];
		int c1 = o1 instanceof Object[] ? countEdges((Object[]) o1, serie) : 1;
		int c2 = o2 instanceof Object[] ? countEdges((Object[]) o2, serie) : 1;
		return (serie ? SERIE : PARALELO).equals(eo[0]) ? c1 + c2 : Math.max(c1, c2);
	}

	private static void setEdgesDim(Object[] eo, Map<Edge, float[]> edge2dim, float d, boolean serie) {
		boolean mult = (serie ? PARALELO : SERIE).equals(eo[0]);
		Object o1 = eo[2];
		Object o2 = eo[3];
		float m1 = 1f, m2 = 1f;
		if (mult) {
			if (o1 instanceof Object[])
				m1 = countEdges((Object[]) o1, serie);
			if (o2 instanceof Object[])
				m2 = countEdges((Object[]) o2, serie);
			if (m1 > m2) {
				m2 = m1 / m2;
				m1 = 1f;
			} else {
				m1 = m2 / m1;
				m2 = 1f;
			}
		}
		if (o1 instanceof Object[])
			setEdgesDim((Object[]) o1, edge2dim, d * m1, serie);
		else
			edge2dim.get(o1)[serie ? 2 : 3] = d * m1;
		if (o2 instanceof Object[])
			setEdgesDim((Object[]) o2, edge2dim, d * m2, serie);
		else
			edge2dim.get(o2)[serie ? 2 : 3] = d * m2;
	}

	private static void setEdgesPos(Map<Edge, float[]> edge2dim, Object[] eo, Vertex v0, float pos0X, float pos0Y) {
		boolean serie = SERIE.equals(eo[0]);
		Object o1 = eo[2];
		Object o2 = eo[3];
		float pos1X = -1, pos1Y = -1, pos2X = -1, pos2Y = -1;
		Vertex v1 = null, v2 = null;

		float[] dim1 = null, dim2 = null;
		if (o1 instanceof Object[])
			dim1 = (float[]) ((Object[]) o1)[1];
		else
			dim1 = edge2dim.get(o1);

		if (o2 instanceof Object[])
			dim2 = (float[]) ((Object[]) o2)[1];
		else
			dim2 = edge2dim.get(o2);

		if (serie) {
			// série: mesmo Y
			pos1Y = pos2Y = pos0Y;
			// ... X diferentes (o vértice ajuda a decidir se é o 1 ou o 2 que
			// vem antes)
			int first1 = selectFirst(o1, o2, v0);
			if (first1 == 1) {
				pos1X = pos0X;
				pos2X = pos1X + dim1[2];
			} else if (first1 == 2) {
				pos2X = pos0X;
				pos1X = pos2X + dim2[2];
			}

			Vertex vn = nextVertex(v0, first1 == 1 ? o1 : (first1 == 2 ? o2 : null));
			if (first1 == 1) {
				v1 = v0;
				v2 = vn;
			} else {
				v2 = v0;
				v1 = vn;
			}
		} else {
			// paralelo: mesmo X...
			pos1X = pos2X = pos0X;
			v1 = v0;
			v2 = v0;
			// ... Y diferentes (tanto faz se o 1 ou o 2 vai em cima)
			pos1Y = pos0Y;
			pos2Y = pos1Y + dim1[3];
		}

		if (o1 instanceof Object[])
			setEdgesPos(edge2dim, (Object[]) o1, v1, pos1X, pos1Y);
		else {
			dim1[0] = pos1X;
			dim1[1] = pos1Y;
		}
		if (o2 instanceof Object[])
			setEdgesPos(edge2dim, (Object[]) o2, v2, pos2X, pos2Y);
		else {
			dim2[0] = pos2X;
			dim2[1] = pos2Y;
		}
	}

	private static int selectFirst(Object o1, Object o2, Vertex vn1) {
		if (o1 instanceof Object[]) {
			Object[] os = (Object[]) o1;
			int f = selectFirst(os[2], os[3], vn1);
			if (f > 0)
				return 1;
		} else {
			Edge e = (Edge) o1;
			if (e.contains(vn1))
				return 1;
		}

		if (o2 instanceof Object[]) {
			Object[] os = (Object[]) o2;
			int f = selectFirst(os[2], os[3], vn1);
			if (f > 0)
				return 2;
		} else {
			Edge e = (Edge) o2;
			if (e.contains(vn1))
				return 2;
		}

		return 0;
	}

	private static Vertex nextVertex(Vertex v0, Object o) {
		if (o instanceof Object[]) {
			Object[] os = (Object[]) o;

			boolean serie = SERIE.equals(os[0]);
			Object o1 = os[2];
			Object o2 = os[3];

			Vertex v = null;
			if (serie) { // tem de passar pelos dois (o problema é que não
							// sabemos a ordem...)
				v = nextVertex(v0, o1);
				if (v == null) {
					v = nextVertex(v0, o2);
					v = nextVertex(v, o1);
				} else
					v = nextVertex(v, o2);
			} else // tem de passar por um...
				v = nextVertex(v0, o1);
			return v;
		} else {
			Edge e = (Edge) o;
			if (e.contains(v0))
				return e.getOpposite(v0);
			else
				return null;
		}
	}
}
