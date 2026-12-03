public class BST <K extends Comparable<K>, T> implements IBST<K, T>{

    BSTNode<K,T> root, current;
    private int nbKeys;     // to keep record of keys amount

    public BST(){
        root = current = null;
        nbKeys = 0;
    }

    public boolean empty(){
        return root == null;
    }

    public int size(){
        return nbKeys;
    }

    public boolean findKey(K key){
        BSTNode<K,T> p, q;
        p = q = root;

        if(empty())
            return false;
        while(p != null){
            q = p;
            if(key.compareTo(p.key) == 0){ // it is the same key
                current = p;
                return true;
            }
            else if(key.compareTo(p.key) < 0)       // the wanted key less than p's
                p = p.left;
            else
                p = p.right;        // the wanted key greater than p's
        }
        current = q;
        return false;
    }

    public T retrieve(){
        return current.data;
    }

    public boolean insert(K key, T data){
        BSTNode<K,T> p, q;
        q = current;

        if(findKey(key)){       // if false, key shall be set on the parent of the new node
            current = q;
            return false;
        }

        p = new BSTNode<K, T>(key, data);
        if(empty())
            root = current = p;
        else{

            if(key.compareTo(current.key) > 0)
                current.right = p;
            else
                current.left = p;
            current = p;
        }
        nbKeys++;
        return true;
    }

    public boolean removeKey(K key){
        BSTNode<K, T> p,q;
        p = root;
        q = null;
        boolean found = false;

        while(p != null && !found){
            if(key.compareTo(p.key) < 0){
                q = p;
                p = p.left;
            }
            else if(key.compareTo(p.key) > 0){
                q = p;
                p = p.right;
            }
            else
                found = true;       // if that is reached,then key.compareTo(p.key) = 0, loop shall break
        }

        if(!found)
            return false;

        if(p.left != null && p.right != null){
            BSTNode<K, T> min = p.right;
            q = p;
            while(min.left != null){
                q = min;
                min = min.left;
            }
            p.data = min.data;
            p.key = min.key;
            deleteNode(min, q);
        }
        else
            deleteNode(p, q);
        current = root;
        nbKeys--;
        return true;
    }

    private void deleteNode(BSTNode<K, T> n, BSTNode<K, T> parent){
        BSTNode<K, T> child;
        if(n.left != null)      // one side must be at least null
            child = n.left;
        else
            child = n.right;

        if(parent == null)
            root = child;
        else{
            if(n.key.compareTo(parent.key) < 0)
                parent.left = child;
            else
                parent.right = child;
        }
    }

    public LinkedList<T> inOrder(){
        LinkedList<T> treeData = new LinkedList<T>();
        inOrderRec(root, treeData);
        return treeData;
    }

    private void inOrderRec(BSTNode<K, T> p, LinkedList<T> list){
        if(p == null)
            return;
        inOrderRec(p.left, list);
        list.insert(p.data);        // insert data as before going right
        inOrderRec(p.right, list);
    }

    public LinkedList<T> rangeSearch(K low, K high){
        LinkedList<T> treeData = new LinkedList<T>();
        rangeSearchRec(low, high, root, treeData);
        return treeData;
    }

    private void rangeSearchRec(K l, K h, BSTNode<K, T> p, LinkedList<T> list){
        if(p == null)
            return;

        if(l.compareTo(p.key) < 0)
            rangeSearchRec(l, h, p.left, list);
        if(l.compareTo(p.key) <= 0 && h.compareTo(p.key) >= 0)
            list.insert(p.data);    // if in range then insert
        if(h.compareTo(p.key) > 0)
            rangeSearchRec(l, h, p.right, list);
    }

    public int height(){
        return heightRec(root);
    }

    private int heightRec(BSTNode<K, T> p){
        if(p == null)
            return 0;
        int leftHeight = heightRec(p.left);
        int rightHeight = heightRec(p.right);

        if(leftHeight > rightHeight)
            return 1 + leftHeight;
        else
            return 1 + rightHeight;
    }

    public int nbKeyComp(K key){
        BSTNode<K, T> p = root;
        int count = 0;
        // once key is found, break. increment is already done as long p!= null.
        while(p != null){
            count++;
            if(key.compareTo(p.key) == 0)
                break;
            else if(key.compareTo(p.key) < 0)
                p = p.left;
            else
                p = p.right;
        }
        return count;
    }
}
