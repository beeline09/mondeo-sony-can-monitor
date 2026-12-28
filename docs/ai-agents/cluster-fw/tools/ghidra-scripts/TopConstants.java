// TopConstants.java -- lists the scalar constants >= min that appear in instruction operands,
// and the functions that use them.  Arguments: min value, how many top values to print, output file.
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionIterator;
import ghidra.program.model.listing.Instruction;
import ghidra.program.model.listing.InstructionIterator;
import ghidra.program.model.scalar.Scalar;
import ghidra.program.model.symbol.Reference;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class TopConstants extends GhidraScript {
    @Override
    public void run() throws Exception {
        String[] args = getScriptArgs();
        long min = Long.decode(args[0]);
        int top = Integer.decode(args[1]);
        PrintWriter out = new PrintWriter(args[2], "UTF-8");
        Map<Long, Integer> count = new HashMap<Long, Integer>();
        Map<Long, Set<String>> users = new HashMap<Long, Set<String>>();
        Instruction ins;
        InstructionIterator it = currentProgram.getListing().getInstructions(true);
        while (it.hasNext()) {
            ins = it.next();
            for (int i = 0; i < ins.getNumOperands(); i++) {
                for (Object o : ins.getOpObjects(i)) {
                    if (o instanceof Scalar) {
                        long v = ((Scalar) o).getUnsignedValue();
                        if (v >= min && v != 0xFFFFFFFFL && v != 0xFFFFFFFFFFL) {
                            Integer c = count.get(v);
                            count.put(v, c == null ? 1 : c + 1);
                            Function f = getFunctionContaining(ins.getAddress());
                            Set<String> s = users.get(v);
                            if (s == null) {
                                s = new LinkedHashSet<String>();
                                users.put(v, s);
                            }
                            if (s.size() < 12) {
                                s.add(f == null ? "?" : f.getEntryPoint().toString());
                            }
                        }
                    }
                }
            }
        }
        List<Long> values = new ArrayList<Long>(count.keySet());
        Collections.sort(values, new Comparator<Long>() {
            public int compare(Long a, Long b) {
                return count.get(b) - count.get(a);
            }
        });
        out.println("value      uses  functions");
        for (int i = 0; i < Math.min(top, values.size()); i++) {
            long v = values.get(i);
            out.println(String.format("%08X   %5d  %s", v, count.get(v), users.get(v).toString().replace(", ", " ")));
        }
        // functions by their lowest referenced peripheral-like constant
        out.println();
        out.println("== instructions with operand >= " + String.format("%#x", min) + " (grouped by 64 KB page of the value)");
        TreeMap<Long, List<String>> pages = new TreeMap<Long, List<String>>();
        it = currentProgram.getListing().getInstructions(true);
        while (it.hasNext()) {
            ins = it.next();
            for (int i = 0; i < ins.getNumOperands(); i++) {
                for (Object o : ins.getOpObjects(i)) {
                    if (o instanceof Scalar) {
                        long v = ((Scalar) o).getUnsignedValue();
                        if (v >= min && v != 0xFFFFFFFFL && v != 0xFFFFFFFFFFL) {
                            long page = v & ~0xFFFFL;
                            List<String> l = pages.get(page);
                            if (l == null) {
                                l = new ArrayList<String>();
                                pages.put(page, l);
                            }
                            if (l.size() < 6) {
                                l.add(ins.getAddress() + ": " + ins.toString());
                            }
                        }
                    }
                }
            }
        }
        for (Map.Entry<Long, List<String>> e : pages.entrySet()) {
            out.println(String.format("%08Xxxxx: %s", e.getKey(), e.getValue().toString().replace(", ", " | ")));
        }
        out.close();
        println("TopConstants: " + values.size() + " distinct values, written to " + args[2]);
    }
}
