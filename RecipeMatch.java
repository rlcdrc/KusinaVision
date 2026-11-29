
import org.json.JSONObject;

// RecipeMatch.java
public class RecipeMatch {
    public final JSONObject recipe;
    public final double score;
    public final int availableCount;
    public final int totalCount;

    public RecipeMatch(JSONObject recipe, double score, int availableCount, int totalCount) {
        this.recipe = recipe;
        this.score = score;
        this.availableCount = availableCount;
        this.totalCount = totalCount;
    }
}