package org.tradinglab.reference;

import org.tradinglab.application.Capstone;
import org.tradinglab.storage.Journal;
import org.tradinglab.storage.ChunkStore;
import org.tradinglab.storage.Restore;
import org.tradinglab.resilience.Replica;
import org.tradinglab.exchange.OrderLifecycle;

import java.nio.file.*;

public final class Demo {
    private Demo() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("use capstone, seeded, inspect, restore or replicate");
        switch (args[0]) {
            case "capstone" -> {
                if (args.length != 2) throw new IllegalArgumentException("capstone <empty lab directory>");
                System.out.println(Capstone.run(Path.of(args[1])));
            }
            case "seeded" -> {
                if (args.length != 3) throw new IllegalArgumentException("seeded <seed> <count>");
                OrderLifecycle.seeded(Long.parseLong(args[1]),Integer.parseInt(args[2])).forEach(System.out::println);
            }
            case "inspect" -> {
                if (args.length != 2) throw new IllegalArgumentException("inspect <lab WAL>");
                Path journal = Path.of(args[1]);
                if (!Files.isRegularFile(journal)) throw new IllegalArgumentException("lab WAL is missing");
                var replay = Journal.read(journal);
                System.out.printf("frames=%d validBytes=%d truncated=%s%n",
                        replay.events().size(),replay.validBytes(),replay.truncated());
            }
            case "restore" -> {
                if (args.length != 2) throw new IllegalArgumentException("restore <owned lab run directory>");
                Path run = Path.of(args[1]).toRealPath();
                Path chunks = run.resolve("chunks");
                Path output = run.resolve("recovered-from-manifest.wal");
                if (Files.isSymbolicLink(chunks) || Files.exists(output,LinkOption.NOFOLLOW_LINKS)) {
                    throw new IllegalArgumentException("use an owned lab run with a new restore destination");
                }
                Restore.restore(chunks,ChunkStore.loadManifest(run.resolve("manifest.tlm")),output);
                System.out.println("Restored " + output);
            }
            case "replicate" -> {
                if (args.length != 3) throw new IllegalArgumentException("replicate <primary wal> <secondary wal>");
                var primary = Path.of(args[1]);
                var secondary = Path.of(args[2]);
                if (!Files.isRegularFile(primary) || primary.toAbsolutePath().normalize().equals(secondary.toAbsolutePath().normalize())
                        || Files.exists(secondary) && Files.isSameFile(primary,secondary)) {
                    throw new IllegalArgumentException("supply separate, lab-owned primary and secondary WAL paths");
                }
                var committed = Journal.read(primary);
                if (committed.truncated()) throw new IllegalStateException("repair primary tail first");
                System.out.println("Replica watermark " + Replica.sync(secondary,committed.events()));
            }
            default -> throw new IllegalArgumentException("use capstone, seeded, inspect, restore or replicate");
        }
    }
}
