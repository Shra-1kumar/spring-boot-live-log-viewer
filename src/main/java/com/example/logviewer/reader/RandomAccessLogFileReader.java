package com.example.logviewer.reader;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RandomAccessLogFileReader implements LogFileReader{

	private final Path path;
    private RandomAccessFile raf;
    private long offset;

    public RandomAccessLogFileReader(Path path) throws IOException {
        this.path = path;
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        if (!Files.exists(path)) {
            Files.createFile(path);
        }
        this.raf = new RandomAccessFile(path.toFile(), "r");
        this.offset = this.raf.length();
    }

    @Override
    public synchronized List<String> readLastLines(int maxLines) throws IOException {
        long length = raf.length();
        if (length == 0 || maxLines <= 0) {
            offset = length;
            return List.of();
        }
        long pos = Math.max(0, length - 65536);
        raf.seek(pos);
        byte[] buffer = new byte[(int) (length - pos)];
        raf.readFully(buffer);
        String[] lines = new String(buffer, StandardCharsets.UTF_8).split("\\R");
        Deque<String> window = new ArrayDeque<>(maxLines);
        for (String line : lines) {
            if (window.size() == maxLines) {
                window.pollFirst();
            }
            window.addLast(line);
        }
        offset = length;
        return new ArrayList<>(window);
    }

    @Override
    public synchronized List<String> readNewLines() throws IOException {
        long length = raf.length();
        if (length < offset) {
            raf.close();
            raf = new RandomAccessFile(path.toFile(), "r");
            offset = 0;
        }
        if (length == offset) {
            return List.of();
        }
        raf.seek(offset);
        List<String> newLines = new ArrayList<>();
        String line;
        while ((line = raf.readLine()) != null) {
            newLines.add(new String(line.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8));
        }
        offset = raf.getFilePointer();
        return newLines;
    }

    @Override
    public void close() throws IOException {
    	if(raf != null) {
        raf.close();
    	}
    }
}
