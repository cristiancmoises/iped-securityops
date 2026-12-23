import java.io.*;
import java.nio.*;
import java.nio.file.*;
import net.sf.oereader.*;

public final class VerifyDbxTree {
    interface Check { void run() throws Exception; }
    private static void reject(Check c) throws Exception {
        try { c.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("invalid tree was not rejected");
    }
    private static void checkNode(Path f,int off,int count) throws Exception {
        OEData d=new OEData(f.toFile());
        try {
            OETree t=new OETree(d,off);
            if(t.getBodyentries()!=count) throw new AssertionError("body count changed");
        } finally { d.close(); }
    }
    private static int messages(Path f) throws Exception {
        OEReader r=new OEReader();
        try { if(!r.open(f.toFile())) throw new AssertionError("invalid header"); return r.getMessages().size(); }
        finally {r.close();}
    }
    public static void main(String[] a) throws Exception {
        Path p=Path.of(a[0]), o=Path.of(a[1]);
        checkNode(p.resolve("positive.dbx"),0x3000,1);
        reject(()->checkNode(p.resolve("positive.dbx"),0,1));
        reject(()->checkNode(p.resolve("positive.dbx"),0x35f8,1));
        if(messages(p.resolve("positive.dbx"))!=1) throw new AssertionError("one message");
        reject(()->checkNode(p.resolve("truncated-node.dbx"),0x35e0,1));
        if(messages(p.resolve("two-nodes.dbx"))!=2) throw new AssertionError("two messages");
        reject(()->messages(p.resolve("duplicate-node.dbx")));
        reject(()->messages(p.resolve("invalid-child.dbx")));
        System.out.println("DBX_TREE_BOUNDS_PASS");
        // The header fits, but its recorded body doesn't fit the file.
    }
}
