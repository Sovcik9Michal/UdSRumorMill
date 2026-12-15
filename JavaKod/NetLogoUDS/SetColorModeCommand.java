import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class SetColorModeCommand implements Command {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.commandSyntax(new int[]{Syntax.NumberType()});
    }

    @Override
    public void perform(Argument[] args, Context context) throws ExtensionException {
        try {
            int mode = args[0].getIntValue();
            RumorSimulation.setColorMode(mode);
        } catch (Exception e) {
            throw new ExtensionException(e.getMessage());
        }
    }
}
