package hcdc.mangarin.ipt101_hash_logo;

public class NewsItem {
    public final int id;
    public final String title;
    public final String category;
    public final String author;
    public final String source;
    public final String time;
    public final String body;
    public final int imageRes;
    public final String assetPath;

    public NewsItem(int id, String title, String category, String author,
                    String source, String time, String body, int imageRes, String assetPath) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.author = author;
        this.source = source;
        this.time = time;
        this.body = body;
        this.imageRes = imageRes;
        this.assetPath = assetPath;
    }

    public NewsItem(int id, String title, String category, String author,
                    String source, String time, String body, int imageRes) {
        this(id, title, category, author, source, time, body, imageRes, null);
    }
}
