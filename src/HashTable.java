import java.util.Arrays;
import java.util.Iterator;

public class HashTable <K,V>  {
    private long capacity = 13;
    private HashEntry<K,V>[] table;
    private long entryCount;
    protected static final double loadFactor = 0.5;
    protected static final String collisionHandling = "DH";
    protected static final String hashCode = "SSF";

    HashTable() {
        table = new HashEntry [(int) capacity];
        for (int i = 0; i < (int) capacity; i++)
            table[i] = null;
        entryCount = 0;
    }

    void checkCapacity() {
        if ((double) entryCount / capacity >= loadFactor){
            capacity = capacity * 2;
            long a = capacity + 1;
            while(!isPrime(a))
                a+= 2;
            capacity = a;
            HashEntry<K,V> [] temp = Arrays.copyOf(table, (int)capacity);
            entryCount = 0;
            table = new HashEntry[(int)capacity];
            for (int i = 0; i < temp.length; i++){
                if(isOccupied(i, temp))
                    add(temp[i]);
            }
        }
    }

    long getHashCode(K key){
        long hashcode = 0; String s = key.toString(); long newHashCode = 0;
        if(hashCode.equals("SSF")){
            for (int i = 0; i < s.length(); i++){
                hashcode += (int)(s.charAt(i));
            }}
        else if(hashCode.equals("PAF")){
            for (int i = 0; i < s.length(); i++){
                hashcode = 33*hashcode + s.charAt(i);
            }
        }
        return hashcode;
    }

    boolean isPrime(long num) {
        boolean isIt = true;
        for (int i = 2; i < num; i++){
            if (num % i == 0){
                isIt = false; break;
            }
        }
        return isIt;
    }

    boolean isOccupied(long index, HashEntry<K,V> [] arr){
        if((int)index >= capacity)
            return false;

        if(arr[(int)index] != null)  //&& !((arr[(int)index].toString()).isEmpty())
            return true;
        else return false;
    }

    void add(HashEntry<K,V>  h) {
        long hashcode = getHashCode(h.getKey());
        long index = ((hashcode % capacity) + capacity) % capacity;
     //   System.out.println(index);
         if(isOccupied(index,table)){
             SearchEngineTest.totalCollisionCount ++;
            if(collisionHandling.equals("LP")){
                do{
                    index = (index + 1) % capacity;
                }while(isOccupied(index,table));
            }
            else{ //double hash DH
                long h1 = index;
                long h2 = 7 - (hashcode % 7);
                int j = 1;
                do{
                    long temp = (h1 + j * h2);
                    index = (temp % capacity + capacity) % capacity;
                    j++;
                } while(isOccupied(index,table));

            }
        }
        table[(int)index] = h;
         entryCount++;
         checkCapacity();
    }

    long getKeyIndex(K key){
      //  assert this.containsKey(key);
        long hashcode = getHashCode(key);
        long index = ((hashcode % capacity) + capacity) % capacity;

        if(isOccupied(index,table) && !table[(int)index].getKey().equals(key)){
            if(collisionHandling.equals("LP")){
                index = (index+1) % capacity;
                while(isOccupied(index,table)){
                    if(table[(int)index].getKey().equals(key))
                        break;
                    index = (index+1) % capacity;
                }
            }
            else{//DH
                int j = 1;
                long h1 = index;
                long h2 = 7 - (hashcode%7);
                while(isOccupied(index,table)){
                    index = ((h1 + j*h2) % capacity + capacity) % capacity;
                    if(table[(int)index] != null && table[(int)index].getKey().equals(key))
                        break;
                    j++;
                }
            }
        }
        return index;
    }

     boolean containsKey(K key){
        long hashcode = getHashCode(key);
        long index = ((hashcode % capacity) + capacity) % capacity;

           if(isOccupied(index,table) && (table[(int)index].getKey()).equals(key))
               return true;

           else{
               if(collisionHandling.equals("LP")){
                   index = (index +1) % capacity;
                   long searchCount = 0;
                   while(isOccupied(index,table) && searchCount < capacity){
                       if(table[(int)index].getKey().equals(key)) {
                           return true;
                       }
                       index = (index+1) % capacity;
                       searchCount++;
                   }
               }
               else{//DH
                   long h1 = index;
                   long h2 = (7 - (hashcode % 7));
                   int j = 1;
                   while(j < capacity){  //j nin capacity kadar bakması içime sinmedi
                       long temp = h1 + j*h2;
                       index = ((temp % capacity) + capacity) % capacity;
                       if(isOccupied(index,table) && table[(int)index].getKey().equals(key)){
                           return true;
                       }
                       j++;
                   }
               }
           }
           return false;
    }

    SortedDictionary  toSortedDictionary(){ //HashTable<String,Integer> --> SortedDic(Article,Integer)
        SortedDictionary dic = new SortedDictionary();
        long index = 0; long valueCounter = 0;
        while(valueCounter < entryCount){
            if(isOccupied(index,table)){
                String articleID = (String) table[(int)index].getKey();
                int count = (int) table[(int)index].getValue();
                Article a = SearchEngineTest.Article_Map.getValue(articleID);
                HashEntry<Article,Integer> h = new HashEntry<>(a,count);
                dic.add(h);
                valueCounter++;
            }
            index++;
        }
        return dic;
    }

     V getValue(K key){
        long index = getKeyIndex(key);
        if(table[(int)index] == null)
            return null;
        V value = table[(int)index].getValue();
        return value;
    }

     void setValue(K key, V newValue){
        assert this.containsKey(key);
        long index = getKeyIndex(key);
        table[(int)index].setValue(newValue);
    }

     long getEntryCount(){
        return entryCount;
    }

     HashEntry<K,V>  [] getTable(){
        return table;
    }


}
