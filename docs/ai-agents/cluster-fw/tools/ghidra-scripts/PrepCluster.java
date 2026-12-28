// PrepCluster.java -- runs before the auto-analysis of a Convers+ cluster firmware image.
// Adds the RAM the code refers to and the external data-flash image (fonts and pictures)
// so that pointers into them resolve.  Argument: path of the data-flash image.
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.address.AddressSpace;
import ghidra.program.model.mem.Memory;
import ghidra.program.model.mem.MemoryBlock;
import java.io.File;
import java.nio.file.Files;

public class PrepCluster extends GhidraScript {
    @Override
    public void run() throws Exception {
        String[] args = getScriptArgs();
        Memory mem = currentProgram.getMemory();
        AddressSpace sp = currentProgram.getAddressFactory().getDefaultAddressSpace();

        Address ram = sp.getAddress(0x20000000L);
        if (mem.getBlock(ram) == null) {
            MemoryBlock b = mem.createUninitializedBlock("RAM", ram, 0x20000, false);
            b.setRead(true);
            b.setWrite(true);
            b.setExecute(true);
            b.setVolatile(true);
            println("PrepCluster: RAM 0x20000000+0x20000");
        }

        if (args.length > 0) {
            byte[] data = Files.readAllBytes(new File(args[0]).toPath());
            Address df = sp.getAddress(0x30000000L);
            if (mem.getBlock(df) == null) {
                MemoryBlock b = mem.createInitializedBlock("DATAFLASH", df, data.length, (byte) 0, monitor, false);
                mem.setBytes(df, data);
                b.setRead(true);
                b.setWrite(false);
                b.setExecute(false);
                println("PrepCluster: DATAFLASH 0x30000000+" + Long.toHexString(data.length));
            }
        }
    }
}
