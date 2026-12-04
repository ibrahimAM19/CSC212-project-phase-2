
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    private BSTNode<K, T> root, current;
    private int count;

    public BST() {
        root = current = null;
        count = 0;
    }

    public boolean empty() {
        return root == null;
    }

    public int size() {
        return count;
    }

    public boolean findKey(K key) {
        if (root == null)
            return false;

        BSTNode<K, T> p = root, q = root;

        while (p != null) {
            q = p;
            if (key.compareTo(p.key) == 0) {
                current = p;
                return true;
            }
            if (key.compareTo(p.key) > 0)
                p = p.right;
            else
                p = p.left;
        }
        current = q;
        return false;

    }

    public T retrieve() {
        return current.data;
    }

    public boolean insert(K key, T data) {
        BSTNode<K, T> p, q = current;

        if (findKey(key)) {
            current = q; // findkey() modified current
            return false; // key already in the BST
        }

        p = new BSTNode<K, T>(key, data);
        if (empty()) {
            root = current = p;
            count++;
            return true;
        } else {
            // current is pointing to parent of the new key
            if (key.compareTo(current.key) < 0)
                current.left = p;
            else
                current.right = p;
            current = p;
            count++;
            return true;

        }
    }

    public boolean removeKey(K key) {
        // Search for k
        BSTNode<K, T> p = root;
        BSTNode<K, T> q = null; // Parent of p
        boolean found = false;
        while ((p != null) && (!found)) {
            int res = key.compareTo(p.key);
            if (res < 0) {
                q = p;
                p = p.left;
            } else if (res > 0) {
                q = p;
                p = p.right;
            } else // Found the key
                found = true;
        }
        if (!found)
            return false;

        // key is found
        // Check the three cases
        if ((p.left != null) && (p.right != null)) {
            // Case 3: two children
            // Search for the min in the right subtree
            BSTNode<K, T> min = p.right;
            q = p;
            while (min.left != null) {
                q = min; // q is the father of min (will be used to delete min)
                min = min.left;
            }
            // copy the min on the p which is the node we want to delete
            p.key = min.key;
            p.data = min.data;
            // delete the original min because we have copy it above
            deleteNode(min, q);
        } else // case 1 and 2
            deleteNode(p, q);
        current = root;
        count--;
        return true;
    }

    private void deleteNode(BSTNode<K, T> child, BSTNode<K, T> parent) {
        // parent is the parent of child. The method deletes node child(case 1 and 2)
        BSTNode<K, T> grandChild;

        if (child.left != null)
            grandChild = child.left;
        else
            grandChild = child.right;
        if (parent == null) { // No parent for p, root must change
            root = grandChild;
        } else {
            if (child.key.compareTo(parent.key) < 0) {
                parent.left = grandChild; // connect parnet to grandchild skipping child which is the node we want to
                                          // delete
            } else {
                parent.right = grandChild; // connect parnet to grandchild skipping child which is the node we want to
                                           // delete
            }
        }
    }

    public LinkedList<T> inOrder() {
        LinkedList<T> l = new LinkedList<>();
        recInOrder(root, l);
        return l;
    }

    private void recInOrder(BSTNode<K, T> p, LinkedList<T> l) {
        if (p == null)
            return;
        recInOrder(p.left, l);
        l.insert(p.data);
        recInOrder(p.right, l);
    }

    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> l = new LinkedList<>();
        recRange(root, l, low, high);
        return l;
    }

    private void recRange(BSTNode<K, T> p, LinkedList<T> l, K low, K high) {
        if (p == null) {
            return;
        }
        if (low.compareTo(p.key) > 0) {
            recRange(p.right, l, low, high);
        } else if (high.compareTo(p.key) < 0)
            recRange(p.left, l, low, high);
        else {

            recRange(p.left, l, low, high);
            l.insert(p.data);
            recRange(p.right, l, low, high);
        }
    }

    public int height() {
        return recHeight(root);
    }

    private int recHeight(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        return 1 + max(recHeight(p.left), recHeight(p.right));
    }

    private int max(int a, int b) {
        if (a >= b)
            return a;
        else
            return b;
    }

    public int nbKeyComp(K key) {
        if (root == null)
            return 0;

        BSTNode<K, T> p = root;
        int num = 0;
       
        while (p != null) {
            int c = key.compareTo(p.key);
            num++;
            if (c == 0)
                return num;

            if (c > 0)
                p = p.right;
            else
                p = p.left;
        }
        return num;

    }

}
