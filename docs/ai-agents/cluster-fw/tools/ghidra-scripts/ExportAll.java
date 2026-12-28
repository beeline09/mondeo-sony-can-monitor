// ExportAll.java -- decompiles every function of the program into one text file, each preceded by a header line:
//   ===== FUN_<entry> <thumb|arm> <size in bytes>
// Argument: output file.
import ghidra.app.decompiler.DecompInterface;
import ghidra.app.decompiler.DecompileResults;
import ghidra.app.script.GhidraScript;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionIterator;
import java.io.PrintWriter;

public class ExportAll extends GhidraScript {
    @Override
    public void run() throws Exception {
        String outPath = getScriptArgs()[0];
        DecompInterface ifc = new DecompInterface();
        ifc.toggleCCode(true);
        ifc.toggleSyntaxTree(true);
        ifc.setSimplificationStyle("decompile");
        ifc.openProgram(currentProgram);
        PrintWriter out = new PrintWriter(outPath, "UTF-8");
        int n = 0, failed = 0;
        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        long start = System.currentTimeMillis();
        while (it.hasNext() && !monitor.isCancelled()) {
            Function f = it.next();
            if (f.isExternal()) {
                continue;
            }
            int size = (int) f.getBody().getNumAddresses();
            String mode = f.getEntryPoint().getOffset() % 2 != 0 ? "thumb" : "arm?";
            DecompileResults res = ifc.decompileFunction(f, 60, monitor);
            out.println();
            out.println("// ===== FUN_" + f.getEntryPoint() + " " + mode + " size=" + size);
            if (res != null && res.decompileCompleted() && res.getDecompiledFunction() != null) {
                out.println(res.getDecompiledFunction().getC());
            } else {
                failed++;
                out.println("// DECOMPILE FAILED: " + (res == null ? "null" : res.getErrorMessage()));
            }
            n++;
            if (n % 250 == 0) {
                println(String.format("ExportAll: %d functions, %d failed, %d s", n, failed, (System.currentTimeMillis() - start) / 1000));
                out.flush();
            }
        }
        out.close();
        ifc.dispose();
        println(String.format("ExportAll: done, %d functions, %d failed, %d s, %s", n, failed,
                (System.currentTimeMillis() - start) / 1000, outPath));
    }
}
