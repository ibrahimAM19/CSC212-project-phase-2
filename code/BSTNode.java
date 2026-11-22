public class BSTNode<K, T> {
    public K key;
    public T data;
    public BSTNode<K, T> left;
    public BSTNode<K, T> right;

    public BSTNode(K key, T data) {
        this.key = key;
        this.data = data;
        left = right = null;
    }

    public BSTNode(K key, T data, BSTNode<K, T> left, BSTNode<K, T> right) {
        this.key = key;
        this.data = data;
        this.left = left;
        this.right = right;
    }
}
