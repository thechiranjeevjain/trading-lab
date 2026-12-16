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
        throw new UnsupportedOperationException("Day 20");
    }
    static void transfer(FileChannel source,FileChannel target,long offset,int count,ByteBuffer buffer) throws IOException {
        throw new UnsupportedOperationException("Day 20");
    }
}
