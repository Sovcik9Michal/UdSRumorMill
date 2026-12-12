import org.nlogo.api.DefaultClassManager;
import org.nlogo.api.PrimitiveManager;

public class RumorExtension extends DefaultClassManager {
        @Override
    public void load(PrimitiveManager primitiveManager) {
        primitiveManager.addPrimitive("setup", new SetupCommand());
        primitiveManager.addPrimitive("go", new GoCommand());
        primitiveManager.addPrimitive("set-color-mode", new SetColorModeCommand());
        primitiveManager.addPrimitive("spread-with-mouse", new MouseCommand());
        primitiveManager.addPrimitive("clique", new CliqueReporter());
        primitiveManager.addPrimitive("previous-clique", new PreviousCliqueReporter());
        primitiveManager.addPrimitive("ticks", new TicksReporter());
        primitiveManager.addPrimitive("knows-rumor-count", new KnowsRumorReporter());
    }
}
