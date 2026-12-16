package org.tradinglab.storage;

import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class PositionalCopy {
    private PositionalCopy() {}

    public static long copy(Path source,Path target,int chunkSize,int workers) throws IOException,InterruptedException {
        if (chunkSize <= 0 || chunkSize > 4*1024*1024 || workers <= 0 || workers > 16) throw new IllegalArgumentException();
        if (Files.exists(target) && Files.isSameFile(source,target)) throw new IllegalArgumentException("same file");
        var temp = Files.createTempFile(target.toAbsolutePath().getParent(),".copy-",".tmp");
        try {
            long size;
            try (var input = FileChannel.open(source,StandardOpenOption.READ);
                 var output = FileChannel.open(temp,StandardOpenOption.WRITE);
                 var pool = Executors.newFixedThreadPool(workers)) {
                size = input.size();
                var work = new ArrayList<Callable<Void>>();
                for (int worker=0;worker<workers;worker++) {
                    long first = (long)worker * chunkSize;
                    work.add(() -> {
                        var buffer = ByteBuffer.allocate(chunkSize);
                        long stride = (long)workers * chunkSize;
                        for (long pos=first;pos<size;pos+=stride) {
                            transfer(input,output,pos,(int)Math.min(chunkSize,size-pos),buffer);
                            if (Long.MAX_VALUE - pos < stride) break;
                        }
                        return null;
                    });
                }
                for (var future : pool.invokeAll(work)) {
                    try { future.get(); }
                    catch (ExecutionException failed) { throw new IOException("worker failed",failed.getCause()); }
                }
                if (input.size() != size || output.size() != size) throw new IOException("file changed during copy");
                output.force(true);
            }
            Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            return size;
        } finally { Files.deleteIfExists(temp); }
    }

    static void transfer(FileChannel source,FileChannel target,long offset,int count,ByteBuffer buffer) throws IOException {
        buffer.clear().limit(count);
        while (buffer.hasRemaining()) {
            int read = source.read(buffer,offset + buffer.position());
            if (read < 0) throw new EOFException("short source");
            if (read == 0) throw new IOException("no read progress");
        }
        buffer.flip();
        while (buffer.hasRemaining()) {
            if (target.write(buffer,offset + buffer.position()) == 0) throw new IOException("no write progress");
        }
    }
}
