

public class HashEntry <K,V> {
    private K key; private V value;

    HashEntry (K key, V value){
        this.key = key;
        this.value = value;
    }

    V getValue(){
        return value;
    }

    void setValue(V value){
        this.value = value;
    }

    K getKey() {
        return key;
    }

    void setKey(K key){
        this.key = key;
    }
}
