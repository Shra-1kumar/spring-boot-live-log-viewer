package com.example.logviewer.reader;

import java.io.IOException;
import java.util.List;

public interface LogFileReader {

	List<String> readLastLines(int maxLines) throws IOException;
    List<String> readNewLines() throws IOException;
    
 
    void close() throws IOException;

}
