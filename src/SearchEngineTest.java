import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class SearchEngineTest {
   protected static HashTable <String,Article>  Article_Map = new HashTable<>();
   private static HashTable <String,HashTable<String,Integer>> Word_Map = new HashTable<>();
   protected static long totalCollisionCount = 0;
   private static final String searchSelection = "searchByInput";
   private static LinkedList <String> stopWordList = new LinkedList<String>();

   public static void search(String[] str, LinkedList<String> inputWords){
       for(int i = 0; i < str.length; i++){
           if(!stopWordList.contains(str[i]))
               inputWords.add(str[i]);
       }  //aranan kelimelerden stop-wordleri çıkardım ve listeye ekledim

       LinkedList<Article> zeroList = new LinkedList<>(); //searchWordlerden bazılarını hiç içermeyen article listesi
       SortedDictionary total_article_count = new SortedDictionary(); //key:article - value:toplamcount

       for (int i = 0; i < inputWords.size(); i++){ //her bir word için
           String word = inputWords.get(i);
           if(Word_Map.getValue(word) != null) {
               SortedDictionary dicAll = (Word_Map.getValue(word)).toSortedDictionary();//wordün countMapi sortedDice aktarılır
               if (!dicAll.isEmpty()) {
                   SortedDictionary dicTop5 = dicAll.getTop5(); //tüm makalelerden ilk 5 makaleye indirgenir

                   if (!dicTop5.isEmpty()) {
                       //total_article_count içine articlelar ve countları toplanarak(güncellenerek) eklenir
                       for (int j = 1; j < dicTop5.size() + 1; j++) {
                           Article a = dicTop5.getKey(j);
                           int count = dicTop5.getValue(j);
                           if (total_article_count.containsArticle(a)) { //article zaten girilmişse countı günceller
                               int oldValue = total_article_count.getValue(a);
                               total_article_count.setValue(a, oldValue + count);
                           } else if (!total_article_count.containsArticle(a)) {
                               HashEntry<Article, Integer> h = new HashEntry<>(a, count);
                               total_article_count.add(h);
                           }
                           if (count == 0)
                               zeroList.add(a); //0 countı olan articlelar zeroListe eklenir, sonra ilgilenilecek
                       }
                   }
               }
           }
       }
       for (int i = 0; i < zeroList.size(); i++){  //zeroListteki articlelar total_article_count listinin en sonuna atılır
           Article a = zeroList.get(i);
           total_article_count.slipToEnd(a);
       }

       //searchWord kullanıcıdan alındıysa article bilgileri yazdırılır
      if(searchSelection.equalsIgnoreCase("searchByInput")){
          System.out.println("TOP 5 MOST RELATED ARTICLES BELOW:");
          for (int i = 1; i < 6; i++){
              if(total_article_count.size() < i)
                  break;
              total_article_count.getKey(i).display();
          }
      }
   }


    public static void main (String[] args) throws FileNotFoundException {
        File articles = new File("src/Articles_1000.csv");
        Scanner scan1 = new Scanner(articles);
        //csv filedan okunan bilgilerle article nesnesi oluşturulur ve Article_Map doldurulur
        long articleCount = 0;
        while(scan1.hasNextLine()){
            String wholeLine = scan1.nextLine();
            String [] str = wholeLine.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");
            String id = str[0],author = str[1],date = str[2],category = str[3],section = str[4],url = str[5],headline = str[6],description = str[7],keywords = str[8],secondHeadline = str[9], text = str[10];
            Article article = new Article(id, author,date,category,section,url,headline,description,keywords,secondHeadline,text);
            HashEntry<String,Article> entry = new HashEntry<>(article.getId(), article);
            Article_Map.add(entry);
            articleCount++;
        } scan1.close();
        System.out.println(articleCount + " articles have loaded, entryCount = " + Article_Map.getEntryCount());

        File stopWords = new File ("src/stop_words_en.txt");
        Scanner scan3 = new Scanner(stopWords);

        while(scan3.hasNextLine()){ //stopWords listesi oluşturulur
            String s = scan3.nextLine();
            if(!s.isEmpty())
                stopWordList.add(s);
        }

        //bunlar aşağıda makalelerin yüzde kaçına bakıldığını görmek için (performans matrisi doldururken kullandım,şu an commenttir orası)
        long totalArticles = Article_Map.getEntryCount();
        double idk = 100.0 / totalArticles;

     long start = System.currentTimeMillis();
        for (int i = 0; i < Article_Map.getEntryCount(); i++){ //Word_Map ve her birinin Count_Map'i oluşturulur
            boolean indexNull = false;
            if(Article_Map.getTable()[i] == null)
                indexNull = true;
            if(!indexNull){
          Article article = Article_Map.getTable()[i].getValue();
          String [] textArray = article.split();
          for (int j = 0; j < textArray.length; j++){ //bir makalenin her bir kelimesine bakılır
              String word = textArray[j];
              if(!stopWordList.contains(word)){ //textarrayin jsinde stop word yoksa

                  if(Word_Map.containsKey(word)){ //wordmapte zaten o word varsa
                      //wordun valuesunu alıp (countmap) o mapte id var mı diye bakıp varsa valuesuna 1 eklenir,yoksa add yapılır
                      HashTable<String,Integer> tempIdCount = Word_Map.getValue(word);
                      if(tempIdCount.containsKey(article.getId())){//article varsa
                          int oldValue = tempIdCount.getValue(article.getId());
                          tempIdCount.setValue(article.getId(),oldValue + 1); //tempIdCount değişince benim eleman da değişir inş
                      }
                      else{ //article yoksa
                          HashEntry<String,Integer> h = new HashEntry<>(article.getId(),1); //buralar çalışırsa allaha inancam
                          tempIdCount.add(h);
                      }
                  }
                  else{ //wordmapte word yoksa
                      HashEntry<String,Integer> id_count = new HashEntry<>(article.getId(),1);
                      HashTable<String,Integer> Count_Map = new HashTable<>();
                      Count_Map.add(id_count);
                      HashEntry<String,HashTable<String,Integer>> word_countmap = new HashEntry<>(word,Count_Map);
                      Word_Map.add(word_countmap);
                  }
              }
          }
          System.out.println("%" + idk*(i+1) + " of articles have been analysed");
            }
        }
        long end = System.currentTimeMillis();

        System.out.println("All the maps are set");
        System.out.println();
        System.out.println(HashTable.loadFactor + " HashFunction: " + HashTable.hashCode + " CollisionHandling: " + HashTable.collisionHandling);
        System.out.println("Collision Count: " + totalCollisionCount);
        System.out.println("Indexing Time: " + ((end-start)/1000.0) + "seconds");

        //search article by id kısmı
        Scanner scan = new Scanner(System.in);
        while(true){
            System.out.println("Enter an article ID to see details.");
            System.out.println("Write 'exit' if you don't want to.");
            String idInput = scan.nextLine();
            if(idInput.equalsIgnoreCase("exit")){
                 break;
            }
            idInput = idInput.toUpperCase();
            if(Article_Map.containsKey(idInput)){
                Article articleTroughID = Article_Map.getValue(idInput);
                System.out.println("Author: " + articleTroughID.author);
                System.out.println("Date: " + articleTroughID.date);
                System.out.println("Category:" + articleTroughID.category);
                System.out.println("Section: " + articleTroughID.section);
                System.out.println("url: " + articleTroughID.url);
                System.out.println("Headline: " + articleTroughID.headline);
                System.out.println("Description: " + articleTroughID.description);
                System.out.println("Keywords: " + articleTroughID.keywords);
                System.out.println("Second Headline: " + articleTroughID.secondHeadline);
                System.out.println("Article: " + articleTroughID.text);
                System.out.println();
            }
            else{
                System.out.println("Article not found. Please enter valid ID.");
            }
        }

        //kullanıcının verdiği kelimeyi aratır
        if(searchSelection.equalsIgnoreCase("searchByInput")) {
            System.out.print("Search Bar//");
            String s = scan.nextLine();
            s = s.toLowerCase();
            String[] str = s.split(" ");
            LinkedList<String> inputWords = new LinkedList<>();
            search(str,inputWords);
        }

        //search.txt dosyasındaki kelimeleri aratır
        else{ //searchSelection = searchByTxt
            File fileSearch = new File("src/search.txt");
            Scanner scan4 = new Scanner(fileSearch);
            long searchStart = System.currentTimeMillis();
            long counter = 0;
            while(scan4.hasNextLine()){
                String s = scan4.nextLine();
                System.out.println("Search Bar//" + s);
                s = s.toLowerCase();
                String[] str = s.split(" ");
                LinkedList<String> inputWords = new LinkedList<>();
                search(str,inputWords);
                counter++;
                if(counter % 100 == 0){
                    System.out.println(counter + " words has been searched");
                }
            }
            long searchEnd = System.currentTimeMillis();
            System.out.println("Average Search Time: " + ((searchEnd-searchStart)) + " mili seconds");
        }



















    }
}
