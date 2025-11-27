
public class Article {
    String author, date, category, section, url, headline, text, id, description, keywords, secondHeadline;
    public Article(String id,String author, String date, String category, String section, String url,String headline,String description, String keywords, String secondHeadline,String text){
        this.id = id;
        this.author = author;
        this.date = date;
        this.category = category;
        this.section = section;
        this.url = url;
        this.headline = headline;
        this.description = description;
        this.keywords = keywords;
        this.secondHeadline = secondHeadline;
        this.text = text;
    }

    public String getId(){
        return id;
    }

    public void display(){
        System.out.println(headline + " - " + author + " / " + date);

    }

    public String[] split() {
        String regex = "[-+=\\s0-9’'\"(){}<>\\[\\]:,‒–—―…!.«»‐?‘’“”;/⁄␠·&@*•^¤¢$€£¥₩₪†‡°¡¿¬#№%‰‱¶′§~¨_|¦⁂☞∴‽※]";
        String[] str = text.split(regex);
        return str;
    }
}
