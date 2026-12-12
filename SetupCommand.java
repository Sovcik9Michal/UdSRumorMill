import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class SetupCommand implements Command {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.commandSyntax(new int[]{
            Syntax.BooleanType(),
            Syntax.NumberType(),
            Syntax.BooleanType()
        });
    }

    @Override
    public void perform(Argument[] args, Context context) throws ExtensionException {
        try {
            boolean seedOne = args[0].getBooleanValue();
            double initClique = args[1].getDoubleValue();
            boolean allowRelearning = args[2].getBooleanValue();
            RumorSimulation.setup(seedOne, initClique, allowRelearning, context);
        } catch (Exception e) {
            throw new ExtensionException(e.getMessage());
        }
    }
}
