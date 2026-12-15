import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class MouseCommand implements Command {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.commandSyntax(new int[]{Syntax.NumberType(), Syntax.NumberType()});
    }

    @Override
    public void perform(Argument[] args, Context context) throws ExtensionException {
        try {
            int mx = args[0].getIntValue();
            int my = args[1].getIntValue();
            RumorSimulation.spreadWithMouse(mx, my);
        } catch (Exception e) {
            throw new ExtensionException(e.getMessage());
        }
    }
}
