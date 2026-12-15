import org.nlogo.api.Patch;

public class PatchData {
    public Patch nlPatch;
    public int timesHeard = 0;
    public int firstHeard = -1;
    public boolean forgotten = false;

    public PatchData(Patch nlPatch) {
        this.nlPatch = nlPatch;
    }

    public boolean heardRumor() {
        return firstHeard >= 0;
    }

    public boolean knowsRumor() {
        return heardRumor() && !forgotten;
    }
}
