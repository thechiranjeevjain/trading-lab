package org.tradinglab.connectivity;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class LineProtocol {
    private LineProtocol() {}

    public static String read(InputStream input,int maxBytes) throws IOException {
        if (maxBytes <= 0) throw new IllegalArgumentException();
        var result = new ByteArrayOutputStream();
        for (int value;(value=input.read())!='\n';) {
            if (value == -1) throw new EOFException("incomplete frame");
            if (result.size() == maxBytes || value < 32 || value > 126) throw new IOException("invalid frame");
            result.write(value);
        }
        return result.toString(StandardCharsets.US_ASCII);
    }
}
