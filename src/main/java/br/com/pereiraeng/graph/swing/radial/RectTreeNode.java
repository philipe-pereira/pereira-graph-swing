package br.com.pereiraeng.graph.swing.radial;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import javax.swing.tree.DefaultMutableTreeNode;

import br.com.pereiraeng.math.Scale2DiOff;
import br.com.pereiraeng.swing.interfaces.Click;
import br.com.pereiraeng.swing.interfaces.DesG;
import br.com.pereiraeng.swing.interfaces.Selec;

/**
 * Classe abstrata dos objetos gráficos que representam nós de um grafo-árvore
 * que têm a largura de todos os seus filhos
 * 
 * @author Philipe PEREIRA
 *
 */
public abstract class RectTreeNode implements DesG, Click, Selec {

	// ------------------- TREE -> GRAPHICS -------------------

	/**
	 * MÉTODO SEMI-ESTÁTICO, PORRA DE JAVA QUE NÃO ACEITA FUNÇÕES ABSTRACT STATIC
	 * 
	 * @param node
	 * @return
	 */
	public abstract RectTreeNode node2block(DefaultMutableTreeNode node);

	/**
	 * 
	 * @param node
	 * @return
	 */
	public abstract boolean isRelated(DefaultMutableTreeNode node);

	public abstract boolean isConnected(RectTreeNode rtn);

	public abstract String toXML();

	public static boolean contains(Collection<RectTreeNode> tnbs, DefaultMutableTreeNode node) {
		for (RectTreeNode tnb : tnbs)
			if (tnb.isRelated(node))
				return true;
		return false;
	}

	// ------------------------ AUXILIARES 1 ------------------------

	// montar e reconstruir os objetos gráficos

	/**
	 * Função que converte uma árvore nos objetos gráficos da sua representação
	 * 
	 * @param node nó da árvore
	 * @param list lista a ser preenchida com os objetos gráficos (devendo conter
	 *             obrigatoriamente pelo menos um objeto, sendo o primeiro da lista
	 *             a raiz)
	 * @param x0   abscissa
	 * @param y0   ordenada
	 * @return objeto gráfico relativo à raiz
	 */
	public static RectTreeNode buildRad(DefaultMutableTreeNode node, Collection<RectTreeNode> list, int x0, int y0) {
		if (list.size() == 0)
			return null;

		RectTreeNode tnbP = list.iterator().next(); // raiz
		if (!tnbP.isRelated(node)) {
			// se 'node' não for a raiz (ela é criada fora da função, não se deve recriar,
			// porém serve de 'seed' para as demais)
			tnbP = tnbP.node2block(node);
			list.add(tnbP);
		}

		return setPosition(list, tnbP, node, x0, y0);
	}

	public static void repairRad(Collection<RectTreeNode> tnbs, DefaultMutableTreeNode root) {
		// 1 remover da lista blocos que não estão na árvore

		Iterator<RectTreeNode> it = tnbs.iterator();

		while (it.hasNext()) {
			RectTreeNode b0 = it.next();
			// para cada bloco da lista

			// indicador de presença na árvore
			boolean flag = false;

			Stack<DefaultMutableTreeNode> arguments = new Stack<>();
			arguments.push(root);

			while (!arguments.empty()) {
				DefaultMutableTreeNode node = arguments.pop();
				RectTreeNode b = (RectTreeNode) node.getUserObject();

				if (b == b0) {
					flag = true;
					break;
				}

				for (int i = 0; i < node.getChildCount(); i++)
					arguments.push((DefaultMutableTreeNode) node.getChildAt(i));
			}

			if (!flag)
				it.remove();
		}

		// -------------------------------
		// 2 mudar as dimensões dos objetos da lista

		repairRad(root, 0, 0);
	}

	private static void repairRad(DefaultMutableTreeNode node, int x0, int y0) {
		RectTreeNode tnbP = (RectTreeNode) node.getUserObject();
		setPosition(null, tnbP, node, x0, y0);
	}

	private static RectTreeNode setPosition(Collection<RectTreeNode> list, RectTreeNode tnbP,
			DefaultMutableTreeNode node, int x0, int y0) {
		tnbP.setPosition(x0, y0);
		int x = x0;
		if (node.getChildCount() == 0) {
			x += 1;
			tnbP.setWf(0);
			tnbP.setWl(0);
		} else {
			int wf = 0, wl = 0;
			for (int i = 0; i < node.getChildCount(); i++) {
				DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
				RectTreeNode tnbC = null;

				if (list == null) {
					tnbC = (RectTreeNode) child.getUserObject();
					repairRad(child, x, y0 + 1);
				} else
					tnbC = buildRad(child, list, x, y0 + 1);

				int w = tnbC.getWidth();
				if (i == 0)
					wf = w;
				if (i == node.getChildCount() - 1)
					wl = w;
				x += w;
			}
			// em função dos filhos, ajusta-se a largura do pai
			tnbP.setWf(wf);
			tnbP.setWl(wl);
		}
		// em função dos filhos, ajusta-se a largura do pai
		tnbP.setWidth(x - x0);

		return tnbP;
	}

	// criar objetos de ligação entre equipamentos

	public static void connU() {

	}

	public static List<int[]> connU(List<RectTreeNode[]> pares, Collection<RectTreeNode> tnbs) {
		// começar conectando os blocos mais próximos
		Collections.sort(pares, new TNBP());

		List<int[]> out = new LinkedList<>();
		Map<Integer, Set<Integer>> congest = new HashMap<>();
		for (RectTreeNode[] es : pares) {
			int x0 = es[0].getX();
			int x1 = es[1].getX();
			boolean f = x0 < x1;
			int h = getH(tnbs, f ? es[0] : es[1], f ? es[1] : es[0]);

			// ver se essa ordenada está livre no período considerado
			Set<Integer> xs = null;
			l: while (true) {
				xs = congest.get(h);
				if (xs != null) {
					for (int x = x0; x <= x1; x++)
						if (xs.contains(x)) {
							h++; // já há uma conexão passando nessa altura, ver a próxima
							continue l;
						}
					break;
				} else
					break;
			}

			// uma vez escolhido h, atualizar a lista de pontos ocupados
			xs = congest.get(h);
			if (xs == null)
				congest.put(h, xs = new HashSet<>());
			for (int x = x0; x <= x1; x++)
				xs.add(x);

			out.add(new int[] { x0, es[0].getY(), h, x1, es[1].getY() });
		}
		return out;
	}

	private static int getH(Collection<RectTreeNode> tnbs, RectTreeNode e0, RectTreeNode e1) {
		int x0 = e0.getX();
		int x1 = e1.getX();

		int out = Math.max(e0.getY(), e1.getY());

		if (x0 + 1 != x1) // se forem contíguos (dist=1), nem precisa buscar
			for (RectTreeNode tnb : tnbs) // ver se entre os dois equipamentos há
				if (x0 < tnb.getX() && tnb.getX() < x1) // alguém mais alto
					out = Math.max(tnb.getY(), out);

		return out + 2;
	}

	private static class TNBP implements Comparator<RectTreeNode[]> {
		@Override
		public int compare(RectTreeNode[] tp1, RectTreeNode[] tp2) {
			return Integer.compare(Math.abs(tp1[0].getX() - tp1[1].getX()), Math.abs(tp2[0].getX() - tp2[1].getX()));
		}
	}

	// ------------------------ AUXILIARES 2 ------------------------

	/**
	 * Função que reconstrói a {@link DefaultMutableTreeNode árvore} a partir dos
	 * {@link RectTreeNode objetos gráficos}
	 * 
	 * @param tnbs relação de objetos gráficos
	 * @return árvore que contém em seus nós os {@link RectTreeNode objetos
	 *         gráficos}
	 */
	public static DefaultMutableTreeNode rebuildTree(Collection<? extends RectTreeNode> tnbs) {
		List<RectTreeNode> list = new ArrayList<>(tnbs);

		RectTreeNode tnb = list.remove(0);
		DefaultMutableTreeNode root = new DefaultMutableTreeNode(tnb);

		rebuildTree(list, root, 1, tnb.getX(), tnb.getX() + tnb.getWidth());

		return root;
	}

	private static void rebuildTree(List<RectTreeNode> list, DefaultMutableTreeNode node, int level, int min, int max) {
		while (true) {
			Iterator<RectTreeNode> it = list.iterator();
			DefaultMutableTreeNode child = null;
			RectTreeNode tnb = null;
			while (it.hasNext()) {
				tnb = it.next();
				if (tnb.getY() == level && tnb.getX() >= min && tnb.getX() < max) {
					child = new DefaultMutableTreeNode(tnb);
					node.add(child);
					it.remove();
					break;
				}
			}
			if (child == null)
				break;
			else
				rebuildTree(list, child, level + 1, tnb.getX(), tnb.getX() + tnb.getWidth());
		}
	}

	// ---------- DRAWING, SELECTION E POSITIONNING -----------

	protected Scale2DiOff grade;

	protected transient boolean selected;

	protected transient int posX, posY, width;

	protected transient int wf, wl;

	public void setWidth(int width) {
		this.width = width;
	}

	public int getWidth() {
		return width;
	}

	public void setWf(int wf) {
		this.wf = wf;
	}

	public void setWl(int wl) {
		this.wl = wl;
	}

	@Override
	public void setSelected(boolean on) {
		this.selected = on;
	}

	@Override
	public boolean isSelected() {
		return this.selected;
	}

	@Override
	public void drawSelection(Graphics2D g) {
		g.setColor(Color.RED);

		BasicStroke s = (BasicStroke) g.getStroke();
		g.setStroke(new BasicStroke(3f));

		g.drawRect(this.posX * this.grade.getWidth(), this.posY * this.grade.getHeight(),
				width * this.grade.getWidth() - 1, this.grade.getHeight() - 1);

		g.setStroke(s);
		g.setColor(Color.BLACK);
	}

	@Override
	public Area getClickableArea() {
		return new Area(new Rectangle2D.Float(this.posX * this.grade.getWidth(), this.posY * this.grade.getHeight(),
				width * this.grade.getWidth(), this.grade.getHeight()));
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
	public void setGrade(Scale2DiOff grade) {
		this.grade = grade;
	}

	@Override
	public void setPosition(int x, int y) {
		this.posX = x;
		this.posY = y;
	}

	@Override
	public int getX() {
		return this.posX;
	}

	@Override
	public int getY() {
		return this.posY;
	}

	@Override
	public Point getLocation() {
		return new Point(getX(), getY());
	}

	public String getXMLgraphics() {
		return String.format("posX=\"%d\" posY=\"%d\" width=\"%d\" wf=\"%d\" wl=\"%d\"", posX, posY, width, wf, wl);
	}

	/**
	 * Função que faz a varredura em profundidade de uma árvore em busca do nó
	 * relacionado a um dado {@link RectTreeNode objeto gráfico}
	 * 
	 * @param node    nó a partir do qual será feita a varredura (e.g., a raiz)
	 * @param graphic {@link RectTreeNode objeto gráfico} relacionado
	 * @return nó relacionado
	 */
	public static DefaultMutableTreeNode getNode(DefaultMutableTreeNode node, RectTreeNode graphic) {
		if (graphic.isRelated(node))
			return node;
		else {
			for (int i = 0; i < node.getChildCount(); i++) {
				DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(i);
				DefaultMutableTreeNode related = getNode(child, graphic);
				if (related != null)
					return related;
			}
		}
		return null;
	}
}
