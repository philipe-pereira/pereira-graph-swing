package br.com.pereiraeng.graph.swing;

import java.awt.event.ActionEvent;

import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreePath;

import br.com.pereiraeng.graph.TreeUtils;
import br.com.pereiraeng.swing.button.SearchBox;

public class SearchTree extends SearchBox implements TreeSelectionListener {
	private static final long serialVersionUID = 1L;

	private transient DefaultMutableTreeNode current;

	private JTree tree;

	public SearchTree(JTree tree) {
		this.tree = tree;
		this.tree.addTreeSelectionListener(this);
	}

	private void performSearch(String text) {
		String content = text.toUpperCase();

		current = TreeUtils.searchTree(current != null ? current : (DefaultMutableTreeNode) tree.getModel().getRoot(),
				content);

		// visibilidade
		if (current != null) {
			TreeModel tm = tree.getModel();
			TreePath ntp = null;
			if (tm instanceof DefaultTreeModel)
				ntp = new TreePath(((DefaultTreeModel) tm).getPathToRoot(current));
			else
				ntp = new TreePath(current.getPath());

			tree.setSelectionPath(ntp);
			tree.scrollPathToVisible(ntp);
		} else
			tree.clearSelection();
	}

	@Override
	public void actionPerformed(ActionEvent event) {
		super.actionPerformed(event);
		performSearch(((JTextField) super.getComponent(0)).getText());
	}

	@Override
	public void valueChanged(TreeSelectionEvent event) {
		if (event.getNewLeadSelectionPath() == null)
			current = null;
	}
}
