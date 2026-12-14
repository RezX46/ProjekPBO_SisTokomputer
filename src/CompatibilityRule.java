import java.util.ArrayList;

public interface CompatibilityRule {
    ArrayList<String> evaluate(ArrayList<PCPart> parts);
}
