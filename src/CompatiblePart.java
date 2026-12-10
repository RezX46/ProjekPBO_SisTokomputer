import java.util.ArrayList;

//Interface part PC yang memiliki aturan kompatibilitas
public interface CompatiblePart {
    String getPartType();

    int getTdpWatt();

    ArrayList<String> getCompatibilitySpecs();
}
