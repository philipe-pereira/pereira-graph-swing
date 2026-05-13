package br.com.pereiraeng.graph.swing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.graph.numbered.VertexN;
import br.com.pereiraeng.math.Scale2DiOff;
import br.com.pereiraeng.swing.interfaces.DesG;

/**
 * Classe do objeto gráfico que desenha um contorno que envolva um conjunto de
 * vértices
 * 
 * @author Philipe PEREIRA
 *
 */
public class VertexesSet extends HashSet<VertexRenderer> implements DesG {
	private static final long serialVersionUID = 1L;

	private final String label;

	private Color color = Color.BLACK;

	private static final int RADIUS = 30, RADIUS_2 = 15;

	public VertexesSet(String label) {
		this.label = label;
	}

	public void setColor(Color color) {
		this.color = color;
	}

	public Collection<Vertex> getVertexes() {
		ArrayList<Vertex> out = new ArrayList<>(this.size());
		for (VertexRenderer vg : this)
			out.add(vg.getVertex());
		return out;
	}

	@Override
	public String toString() {
		return this.label;
	}

	@Override
	public boolean equals(Object anObject) {
		if (this == anObject)
			return true;
		if (anObject instanceof VertexesSet) {
			VertexesSet c = (VertexesSet) anObject;
			return label.equals(c.toString());
		}
		return false;
	}

	@Override
	public int hashCode() {
		return label == null ? super.hashCode() : label.hashCode();
	}

	@Override
	public void drawObject(Graphics2D g) {

		// agrupar
		List<List<int[]>> groups = new LinkedList<>();
		l: for (VertexRenderer dvg : this) {
			int[] node = new int[] { dvg.getX(), dvg.getY() };

			// ver se este vértice está próximo de outro vértice
			for (List<int[]> group : groups) {
				for (int[] n : group) {
					if (Math.abs(n[0] - node[0]) < 2 && Math.abs(n[1] - node[1]) < 2) {
						group.add(node);
						continue l;
					}
				}
			}

			// novo grupo
			List<int[]> group = new LinkedList<>();
			groups.add(group);
			group.add(node);
		}

		List<Point> cs = new ArrayList<>(groups.size());
		for (List<int[]> group : groups) {
			Point p = null;
			int cornerXY = Integer.MAX_VALUE;
			for (int[] node : group) {
				if (node[0] + node[1] < cornerXY) { // mais à noroeste possível
					cornerXY = node[0] + node[1];
					p = new Point(node[0], node[1]);
				}
			}
			cs.add(p);
		}

		// pontos de desenho
		HashSet<Point> hs = new HashSet<>(), vs = new HashSet<>();
		HashMap<Point, Byte> corners = new HashMap<>();
		for (List<int[]> group : groups) {
			for (int[] xy : group) {
				// traço horizontais
				Point p3 = new Point(xy[0], xy[1]);
				if (!hs.remove(p3))
					hs.add(p3);
				Point p1 = new Point(xy[0], xy[1] + 1);
				if (!hs.remove(p1))
					hs.add(p1);

				// traço verticais
				if (!vs.remove(p3))
					vs.add(p3);
				Point p2 = new Point(xy[0] + 1, xy[1]);
				if (!vs.remove(p2))
					vs.add(p2);

				// corner
				Point p0 = new Point(xy[0] + 1, xy[1] + 1);

				Byte corner = corners.get(p3);
				if (corner == null)
					corners.put(p3, (byte) (1 << 3));
				else
					corners.put(p3, (byte) (corner | (byte) (1 << 3)));

				corner = corners.get(p1);
				if (corner == null)
					corners.put(p1, (byte) (1 << 1));
				else
					corners.put(p1, (byte) (corner | (byte) (1 << 1)));

				corner = corners.get(p2);
				if (corner == null)
					corners.put(p2, (byte) (1 << 2));
				else
					corners.put(p2, (byte) (corner | (byte) (1 << 2)));

				corner = corners.get(p0);
				if (corner == null)
					corners.put(p0, (byte) (1 << 0));
				else
					corners.put(p0, (byte) (corner | (byte) (1 << 0)));
			}
		}

		g.setColor(color);

		for (Point h : hs) {
			int x = h.x * grade.getWidth();
			int y = h.y * grade.getHeight() - grade.getHeight() / 2;
			g.drawLine(x - grade.getWidth() / 2 + RADIUS_2, y, x + grade.getWidth() / 2 - RADIUS_2, y);
		}

		for (Point v : vs) {
			int x = v.x * grade.getWidth() - grade.getWidth() / 2;
			int y = v.y * grade.getHeight();
			g.drawLine(x, y - grade.getHeight() / 2 + RADIUS_2, x, y + grade.getHeight() / 2 - RADIUS_2);
		}

		for (Entry<Point, Byte> e : corners.entrySet()) {
			Point p = e.getKey();
			int x = p.x * grade.getWidth() - grade.getWidth() / 2;
			int y = p.y * grade.getHeight() - grade.getHeight() / 2;

			switch (e.getValue()) {
			case 1:
			case 14:
				g.drawArc(x - RADIUS, y - RADIUS, RADIUS, RADIUS, 270, 90);
				break;
			case 2:
			case 13:
				g.drawArc(x, y - RADIUS, RADIUS, RADIUS, 180, 90);
				break;
			case 4:
			case 11:
				g.drawArc(x - RADIUS, y, RADIUS, RADIUS, 0, 90);
				break;
			case 8:
			case 7:
				g.drawArc(x, y, RADIUS, RADIUS, 90, 90);
				break;
			case 5:
			case 10:
				g.drawLine(x, y - RADIUS, x, y + RADIUS);
				break;
			case 3:
			case 12:
				g.drawLine(x - RADIUS, y, x + RADIUS, y);
				break;
			case 6:
				g.drawArc(x - RADIUS, y - RADIUS, RADIUS, RADIUS, 270, 90);
				g.drawArc(x, y, RADIUS, RADIUS, 90, 90);
				break;
			case 9:
				g.drawArc(x, y - RADIUS, RADIUS, RADIUS, 180, 90);
				g.drawArc(x - RADIUS, y, RADIUS, RADIUS, 0, 90);
				break;
			}
		}

		if (cs != null)
			for (Point c : cs)
				g.drawString(this.label, c.x * grade.getWidth() - grade.getWidth() / 2,
						c.y * grade.getHeight() - grade.getHeight() / 2);
	}

	// --------------------- GRID ---------------------

	private Scale2DiOff grade;

	@Override
	public void setGrade(Scale2DiOff grade) {
		this.grade = grade;
	}

	@Override
	public void setDrawable(boolean drawable) {
	}

	@Override
	public boolean isDrawable() {
		return true;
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

	public static List<VertexesSet> createVertexesSets(Map<Integer, String> vertexNum2group,
			Collection<? extends VertexRenderer> vgs) {
		List<VertexesSet> vss = new LinkedList<>();
		for (Entry<Integer, String> e : vertexNum2group.entrySet()) {
			// para cada barra contida em algum grupo...
			String group = e.getValue();
			int vertexNumGroup = e.getKey();

			// procurar existente (caso já tiver sido criado)
			VertexesSet vs = null;
			for (VertexesSet v : vss)
				if (group.equals(v.toString())) {
					vs = v;
					break;
				}

			// criar grupo (caso não tiver sido criado)
			if (vs == null)
				vss.add(vs = new VertexesSet(group));

			for (VertexRenderer vg : vgs) {
				Vertex v = vg.getVertex();
				if (v instanceof VertexN) {
					VertexN vn = (VertexN) v;
					int vertexNum = vn.getNum();
					if (vertexNumGroup == vertexNum) {
						vs.add(vg);
						break;
					}
				}
			}
		}

		// devemos filtrar os grupos que acabaram não recebendo barra nenhuma
		Iterator<VertexesSet> it = vss.iterator();
		while (it.hasNext()) {
			VertexesSet vs = it.next();
			if (vs.size() == 0)
				it.remove();
		}
		return vss;
	}
}
