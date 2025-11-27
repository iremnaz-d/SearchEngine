import java.util.Arrays;

public class SortedDictionary {
    //tam olarak SortedDictionary olmadı sanırım ama işime yarayan bi veri yapısı(?) işte
    private HashEntry<Article,Integer> [] table;
    private int capacity, entryCount;
    private final double loadFactor = 0.7;


    public SortedDictionary(){
        capacity = 13;
        table = new HashEntry[capacity];
        entryCount = 0;
    }

    public int size(){
        return entryCount;
    }

    public void checkCapacity(){
        if(entryCount/(double)capacity >= loadFactor){
            capacity = capacity*2;
            HashEntry<Article,Integer> [] temp = Arrays.copyOf(table,capacity);
            table = temp;
        }
    }

    public boolean isEmpty(){
        return entryCount == 0;
    }

    public void add(HashEntry<Article,Integer> h){
        checkCapacity();
        int hCount = h.getValue();
        Article hArticle = h.getKey();
        if(isEmpty()){
            table[1] = h;
        }
        else{
            boolean flag = false;
            int index = 1;
            while(index <= entryCount && table[index].getValue() > hCount){
                index++;
            }
            makeRoom(index);
            table[index] = h;
        }
        entryCount++;
    }


    public void makeRoom(int index){
        for(int i = entryCount; i > index - 1; i--){
            table[i+1] = table[i];
        }
    }

    public SortedDictionary getTop5 (){
        SortedDictionary newDic = new SortedDictionary();
       assert !isEmpty();
            for (int i = 1; i < 6; i++) {
                if (entryCount < i)
                    break;
                newDic.add(table[i]);
            }

        return newDic;
    }

    public int getValue(int index){
        return table[index].getValue();
    }
    public Article getKey(int index){
        return table[index].getKey();
    }

    public boolean containsArticle(Article a){
        boolean flag = false;
        for (int i = 1; i < entryCount+1; i++){
            if(table[i].getKey().equals(a)) {
                return true;
            }
        }
        return flag;
    }


    public void slipToEnd(Article a){
        int firsIndex = getKeyIndex(a);
        table[entryCount + 1] = table[firsIndex];
        removeGap(firsIndex);
    }

    public void removeGap(int index){
        for (int i = index; i < entryCount + 1; i++){
            table[i] = table[i + 1];
        }
        table[entryCount + 1] = null;
    }

    public int getKeyIndex(Article a){
        assert containsArticle(a);
        int index = 0;
        for (int i = 1; i < entryCount+1; i++){
            if(table[i].getKey().equals(a))
                index = i;
        }
        return index;
    }

    public void setValue(Article a, int newValue){
        int index = getKeyIndex(a);
        table[index].setValue(newValue);
    }

    public int getValue(Article a){
        int index = getKeyIndex(a);
        return table[index].getValue();
    }

}
