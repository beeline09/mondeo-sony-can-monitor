// AnalysisReport.java -- prints what the analysis found: memory, functions, code volume.
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionIterator;
import ghidra.program.model.mem.MemoryBlock;

public class AnalysisReport extends GhidraScript {
    @Override
    public void run() throws Exception {
        for (MemoryBlock b : currentProgram.getMemory().getBlocks()) {
            println(String.format("block %-12s %s-%s init=%b", b.getName(), b.getStart(), b.getEnd(), b.isInitialized()));
        }
        int n = 0, thumb = 0;
        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        while (it.hasNext()) {
            Function f = it.next();
            n++;
            if (f.getEntryPoint().getOffset() % 4 != 0) {
                thumb++;
            }
        }
        Address one = currentProgram.getMinAddress();
        println(String.format("functions=%d (odd-entry(thumb)=%d) instructions=%d defined-data=%d symbols=%d",
                n, thumb, currentProgram.getListing().getNumInstructions(),
                currentProgram.getListing().getNumDefinedData(), currentProgram.getSymbolTable().getNumSymbols()));
        println("first address " + one);
    }
}
