package br.com.pereiraeng.graph.swing.radial;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import br.com.pereiraeng.math.Scale2Di;
import br.com.pereiraeng.swing.LeafOG;

/**
 * Classe do objeto gráfico que mostra um grafo-árvore onde os objetos gráficos
 * que são representados por nós que têm a largura de todos os seus filhos
 * 
 * 
 * @author Philipe PEREIRA
 *
 */
public class RectTreeGraphDrawer extends LeafOG<RectTreeNode> {
	private static final long serialVersionUID = 1L;

	private Collection<RectTreeNode> eqps;

	private List<int[]> connections;

	public RectTreeGraphDrawer(Color background) {
		this(background, 1, 1);
	}

	public RectTreeGraphDrawer(Color background, int dx, int dy) {
		super(background, dx, dy, true, new Scale2Di(60, 60));
	}

	public void setList(Collection<RectTreeNode> eqps) {
		this.eqps = eqps;
		// trocou o que está desenhado, apaga as conexões
		this.connections = null;
	}

	@Override
	public Collection<RectTreeNode> getList() {
		return eqps;
	}

	// conexões em 'U'

	public void createConnections() {
		Collection<RectTreeNode> tnbs = getList();
		Iterator<RectTreeNode> it0 = tnbs.iterator();

		List<RectTreeNode[]> pares = new LinkedList<>();

		int[] xy = new int[2];
		search: while (it0.hasNext()) {
			RectTreeNode em0 = it0.next();

			// calcular os limites
			xy[0] = Math.max(em0.getX(), xy[0]);
			xy[1] = Math.max(em0.getY(), xy[1]);

			// ver se o equipamento já não está pareado
			for (RectTreeNode[] es : pares)
				if (em0 == es[0] || em0 == es[1])
					continue search;

			boolean flag = false;
			Iterator<RectTreeNode> it1 = tnbs.iterator();
			while (it1.hasNext()) {
				RectTreeNode em1 = (RectTreeNode) it1.next();
				if (flag) {
					if (em0.isConnected(em1)) {
						pares.add(new RectTreeNode[] { em0, em1 });
						break;
					}
				} else if (em0 == em1) // achar o mesmo equipamento, para a partir
					flag = true; // daqui começar a busca
			}
		}

		// construir os conectores em função dos pares encontrados
		this.setConnections(RectTreeNode.connU(pares, tnbs));

		// novos limites do grafo
		int hm = xy[1];
		for (int[] h : connections)
			hm = Math.max(h[2], hm);
		setGradeSize(xy[0] + 1, hm + 1);

		repaint();
	}

	public void setConnections(List<int[]> connections) {
		this.connections = connections;
	}

	public List<int[]> getConnections() {
		return connections;
	}

	public void clearConnections() {
		this.connections = null;
	}

	public Rectangle getRectangle(RectTreeNode node) {
		return new Rectangle(node.getX() * scale.getWidth(), node.getY() * scale.getHeight(),
				node.getWidth() * scale.getWidth(), scale.getHeight());
	}

	// ------------------------- DRAWER --------------------------

	@Override
	protected void drawBackground(Graphics2D g) {
		if (connections != null) {
			int step = scale.getWidth() / 2;
			for (int[] gr : connections) {
				g.drawLine(gr[0] * scale.getWidth() + step, (gr[1] + 1) * scale.getHeight(),
						gr[0] * scale.getWidth() + step, gr[2] * scale.getHeight());
				g.drawLine(gr[0] * scale.getWidth() + step, gr[2] * scale.getHeight(), gr[3] * scale.getWidth() + step,
						gr[2] * scale.getHeight());
				g.drawLine(gr[3] * scale.getWidth() + step, (gr[4] + 1) * scale.getHeight(),
						gr[3] * scale.getWidth() + step, gr[2] * scale.getHeight());
			}
		}
	}

	@Override
	protected void drawForeground(Graphics2D g) {
	}

	@Override
	protected boolean isDragable() {
		return false;
	}
}
