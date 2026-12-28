// SeedCode.java -- runs before the auto-analysis of a raw firmware image without symbols (big-endian ARM, BE-32).
// 1. Creates a function at every target of the vector table and of every run of consecutive pointers into the image.
// 2. Scans the whole image for function prologues -- ARM push {..., lr} / sub sp / ldr sp / mov ip, sp and
//    Thumb push {..., lr} -- and creates a function at each, ARM or Thumb by the pattern.
// Arguments: image base address, image file, vector table offset in the image, number of vectors.
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.address.AddressSet;
import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.lang.Register;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.Instruction;
import ghidra.program.model.listing.ProgramContext;
import ghidra.program.model.mem.Memory;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SeedCode extends GhidraScript {
    private byte[] img;
    private long base;
    private AddressSpace space;
    private ProgramContext ctx;
    private Register tmode;

    private long u32(int off) {   // big-endian word
        return (img[off] & 0xFFL) << 24 | (img[off + 1] & 0xFFL) << 16 | (img[off + 2] & 0xFFL) << 8 | (img[off + 3] & 0xFFL);
    }

    private boolean isPtr(long w) {
        long t = w & ~1L;
        return t >= base + 0x100 && t < base + img.length - 4 && (t & 1) != 2;
    }

    private Address at(int off) {
        return space.getAddress(base + off);
    }

    private int seedFunction(int off, int thumb) throws Exception {
        Address a = at(off);
        if (getFunctionAt(a) != null) {
            return 0;
        }
        try {
            ctx.setValue(tmode, a, a, BigInteger.valueOf(thumb));
        } catch (ghidra.program.model.listing.ContextChangeException e) {
            return 0;   // already decoded in the other mode
        }
        disassemble(a);
        return createFunction(a, null) != null ? 1 : 0;
    }

    @Override
    public void run() throws Exception {
        String[] args = getScriptArgs();
        base = Long.decode(args[0]);
        img = Files.readAllBytes(Paths.get(args[1]));
        int vectorOff = args.length > 2 ? Integer.decode(args[2]) : 0x100;
        int vectorCount = args.length > 3 ? Integer.decode(args[3]) : 64;
        space = currentProgram.getAddressFactory().getDefaultAddressSpace();
        ctx = currentProgram.getProgramContext();
        tmode = ctx.getRegister("TMode");
        Memory mem = currentProgram.getMemory();

        // 1. pointer tables (big-endian pointers; bit 0 set = Thumb)
        int tables = 0, fromTables = 0;
        for (int k = 0; k < vectorCount; k++) {
            long w = u32(vectorOff + k * 4);
            if (isPtr(w)) {
                fromTables += seedFunction((int) ((w & ~1L) - base), (int) (w & 1));
            }
        }
        int off = 0;
        while (off + 16 <= img.length) {
            int run = 0;
            while (run < 4096 && off + run * 4 + 4 <= img.length && isPtr(u32(off + run * 4))) {
                run++;
            }
            if (run >= 3) {
                tables++;
                for (int k = 0; k < run; k++) {
                    long w = u32(off + k * 4);
                    fromTables += seedFunction((int) ((w & ~1L) - base), (int) (w & 1));
                }
                off += run * 4;
            } else {
                off += 4;
            }
        }
        println(String.format("SeedCode: pointer tables=%d, functions from them=%d", tables, fromTables));

        // 2a. ARM prologues (big-endian instruction words)
        int arm = 0;
        for (int o = 0; o + 8 <= img.length; o += 4) {
            long w = u32(o);
            boolean yes = (w & 0xFFFF0000L) == 0xE92D0000L && (w & 0x4000) != 0;   // push {..., lr}
            yes |= (w & 0xFFFF0FF0L) == 0xE24DD000L && (w & 0xFF) != 0;             // sub sp, sp, #imm
            yes |= w == 0xE1A0C00DL || w == 0xE52DE004L;                             // mov ip, sp / str lr,[sp,#-4]!
            yes |= (w & 0xFFFFF000L) == 0xE59FD000L && (w & 0xFFF) != 0;             // ldr sp, [pc, #imm]
            yes |= (w & 0x0FF00000L) == 0x09000000L && (w & 0x4000) != 0;            // stmdb with lr
            if (yes) {
                arm += seedFunction(o, 0);
            }
        }
        println(String.format("SeedCode: ARM prologues -> %d functions", arm));

        // 2b. Thumb prologues: big-endian halfword 0xB5xx (push {.., lr}) outside ARM code
        int thumb = 0, candidates = 0;
        for (int o = 0; o + 8 <= img.length; o += 2) {
            if ((img[o] & 0xFF) != 0xB5) {
                continue;
            }
            Address a = at(o);
            Instruction existing = getInstructionContaining(a);
            if (existing != null && !existing.getAddress().equals(a)) {
                continue;
            }
            candidates++;
            thumb += seedFunction(o, 1);
        }
        println(String.format("SeedCode: Thumb push candidates=%d -> %d functions", candidates, thumb));

        long covered = 0;
        for (Instruction ins : currentProgram.getListing().getInstructions(true)) {
            covered += ins.getLength();
        }
        println(String.format("SeedCode: %d functions, code bytes %#x of %#x",
                currentProgram.getFunctionManager().getFunctionCount(), covered, img.length));
        for (String name : new String[] { "ARM Aggressive Instruction Finder", "Aggressive Instruction Finder" }) {
            try {
                setAnalysisOption(currentProgram, name, "true");
                println("SeedCode: enabled '" + name + "'");
            } catch (Exception e) {
                println("SeedCode: cannot enable '" + name + "': " + e);
            }
        }
    }
}
