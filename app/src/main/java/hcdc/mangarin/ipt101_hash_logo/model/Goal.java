package hcdc.mangarin.ipt101_hash_logo.model;

import java.util.Arrays;
import java.util.List;

public class Goal {

    public enum Type { READ, SHARE, LIKE }

    public final String id;
    public final String title;
    public final Type type;
    public final int target;
    public final int coins;

    public Goal(String id, String title, Type type, int target, int coins) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.target = target;
        this.coins = coins;
    }

    public static final List<Goal> ALL = Arrays.asList(
            new Goal("read3", "Read 3 news", Type.READ, 3, 1),
            new Goal("read5", "Read 5 news", Type.READ, 5, 1),
            new Goal("read10", "Read 10 news", Type.READ, 10, 2),
            new Goal("share3", "Share 3 news", Type.SHARE, 3, 1),
            new Goal("share5", "Share 5 news", Type.SHARE, 5, 1),
            new Goal("share10", "Share 10 news", Type.SHARE, 10, 2),
            new Goal("like5", "Like 5 news", Type.LIKE, 5, 1),
            new Goal("like10", "Like 10 news", Type.LIKE, 10, 2)
    );
}
