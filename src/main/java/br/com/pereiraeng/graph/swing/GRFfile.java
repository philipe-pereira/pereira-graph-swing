package br.com.pereiraeng.graph.swing;

import java.awt.Point;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import br.com.pereiraeng.graph.Vertex;
import br.com.pereiraeng.graph.VertexObject;
import br.com.pereiraeng.graph.numbered.VertexN;
import br.com.pereiraeng.core.ExtendedMath;

/**
 * Classe das funções que manipulam o arquivo GRF (coordenadas de vértices e
 * arestas de um grafo a ser desenhado)
 * 
 * @author Philipe PEREIRA
 *
 */
public class GRFfile {

	public static void write(String file, Collection<VertexRenderer> vrs) {
		File f = new File(file);
		if (f.exists())
			f.delete();
		try {
			RandomAccessFile raf = new RandomAccessFile(f, "rw");
			for (VertexRenderer vg : vrs) {
				Vertex v = vg.getVertex();
				if (v instanceof VertexN) {
					VertexN vn = (VertexN) v;
					raf.writeBytes(String.format("%d\t%d\t%d\r\n", vn.getNum(), vg.getX(), vg.getY()));
				} else if (v instanceof VertexObject) {
					VertexObject vo = (VertexObject) v;
					raf.writeBytes(String.format("%s\t%d\t%d\r\n", vo.toString(), vg.getX(), vg.getY()));
				} else
					raf.writeBytes(String.format("%s\t%d\t%d\r\n", v.toString(), vg.getX(), vg.getY()));
			}
			raf.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void write(String file, Map<Integer, Point> newLst) {
		File f = new File(file);
		if (f.exists())
			f.delete();
		try {
			RandomAccessFile raf = new RandomAccessFile(f, "rw");
			for (Entry<Integer, Point> e : newLst.entrySet()) {
				Point p = e.getValue();
				raf.writeBytes(String.format("%d\t%d\t%d\r\n", e.getKey(), p.x, p.y));
			}
			raf.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 
	 * @param file
	 * @param vrs
	 * @return máxima coordenada (x ou y)
	 */
	public static int read(File file, Collection<VertexRenderer> vrs) {
		Map<String, Point[]> pos = read(file.getAbsolutePath());
		int out = 0;
		for (VertexRenderer vg : vrs) {
			Vertex v = vg.getVertex();

			String key = null;
			if (v instanceof VertexN) {
				VertexN vn = (VertexN) v;
				key = String.valueOf(vn.getNum());
			} else if (v instanceof VertexObject) {
				VertexObject vo = (VertexObject) v;
				key = vo.getUserObject().toString();
			} else
				key = v.toString();

			Point[] pts = pos.get(key);
			if (pts != null) {
				for (int i = 0; i < pts.length; i++) {
					Point pt = pts[i];
					vg.setIndex(i);
					vg.setPosition(pt.x, pt.y);
					out = ExtendedMath.max(out, pt.x, pt.y);
				}
			}
		}
		return out;
	}

	public static Map<String, Point[]> read(String filename) {
		Map<String, Point[]> out = new HashMap<>();
		try {
			RandomAccessFile raf = new RandomAccessFile(filename, "r");
			String s;
			while ((s = raf.readLine()) != null) {
				if (s.length() > 0) {
					String[] ss = s.split("\t");
					Point[] pts = new Point[(ss.length - 1) / 2];
					for (int i = 0; i < pts.length; i++)
						pts[i] = new Point(Integer.parseInt(ss[1 + 2 * i]), Integer.parseInt(ss[2 + 2 * i]));
					out.put(ss[0], pts);
				}
			}
			raf.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return out;
	}

	/**
	 * 
	 * @param filename
	 * @param graph
	 * @param vrs
	 * @param preferable
	 * @return
	 */
	public static Point[] read(String filename, Collection<? extends Vertex> graph, Collection<? super VertexRenderer> vrs,
			Map<Vertex, Point> preferable) {
		Map<String, Point[]> key2ps = read(filename);

		Point m = new Point(Integer.MAX_VALUE, Integer.MAX_VALUE), M = new Point(Integer.MIN_VALUE, Integer.MIN_VALUE);
		for (Vertex v : graph) {
			DefaultVertexRenderer avr = new DefaultVertexRenderer(v);
			vrs.add(avr);

			String key = null;
			if (v instanceof VertexN) {
				VertexN vn = (VertexN) v;
				key = String.valueOf(vn.getNum());
			} else if (v instanceof VertexObject) {
				VertexObject vo = (VertexObject) v;
				key = vo.toString();
			} else
				key = v.toString();

			Point[] ps = key2ps.get(key);

			if (ps != null) {
				for (int i = 0; i < ps.length; i++) {
					avr.setIndex(i);
					avr.setPosition(ps[i].x, ps[i].y);
				}
				preferable.put(v, ps[0]);
				m.x = Math.min(m.x, ps[0].x);
				m.y = Math.min(m.y, ps[0].y);
				M.x = Math.max(M.x, ps[0].x);
				M.y = Math.max(M.y, ps[0].y);
			}
		}
		return new Point[] { m, M };
	}

	public static Map<Integer, Point> readIP(String filename) {
		Map<String, Point[]> s2pts = read(filename);
		Map<Integer, Point> out = new LinkedHashMap<>();
		for (Entry<String, Point[]> e : s2pts.entrySet())
			out.put(Integer.parseInt(e.getKey()), e.getValue()[0]);
		return out;
	}
}
