import org.nlogo.api.*;
import org.nlogo.core.Syntax;
import org.nlogo.core.SyntaxJ;

public class CliqueReporter implements Reporter {
    @Override
    public Syntax getSyntax() {
        return SyntaxJ.reporterSyntax(Syntax.NumberType());
    }
}
