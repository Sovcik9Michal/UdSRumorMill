import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class PreviousCliqueReporter implements Reporter {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.reporterSyntax(Syntax.NumberType());
    }

    @Override
    public Object report(Argument[] args, Context context) {
        return RumorSimulation.getPreviousClique();
    }
}
