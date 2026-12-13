import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class GoCommand implements Command {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.commandSyntax(new int[]{
            Syntax.BooleanType(),
            Syntax.BooleanType(),
            Syntax.NumberType(),
            Syntax.BooleanType()
        });
    }

    @Override
    public void perform(Argument[] args, Context context) throws ExtensionException {
        try {
            boolean eightMode = args[0].getBooleanValue();
            boolean allowForgetting = args[1].getBooleanValue();
            double forgetChance = args[2].getDoubleValue();
            boolean allowRelearning = args[3].getBooleanValue();
            RumorSimulation.go(eightMode, allowForgetting, forgetChance, allowRelearning);
        } catch (Exception e) {
            throw new ExtensionException(e.getMessage());
        }
    }
}
