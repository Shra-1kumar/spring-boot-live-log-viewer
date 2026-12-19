package com.example.logviewer.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.logviewer.config.LogStreamProperties;
import com.example.logviewer.reader.LogFileReader;
import com.example.logviewer.reader.RandomAccessLogFileReader;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class LogBroadcasterService {

	private static final Logger log = LoggerFactory.getLogger(LogBroadcasterService.class);

    private final LogStreamProperties props;
    private final Set<SseEmitter> emitters = new CopyOnWriteArraySet<>();
    private LogFileReader reader;

    public LogBroadcasterService(LogStreamProperties props) {
        this.props = props;
    }

    @PostConstruct
    void init() throws IOException {
        this.reader = new RandomAccessLogFileReader(Path.of(props.filePath()));
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(props.emitterTimeoutMs());
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> {
            emitters.remove(emitter);
            emitter.complete();
        });
        emitter.onError(ex -> emitters.remove(emitter));

        try {
            List<String> initial = reader.readLastLines(props.tailLines());
            emitter.send(SseEmitter.event().name("init").data(initial));
        } catch (IOException ex) {
            log.warn("Failed sending initial log snapshot", ex);
            emitters.remove(emitter);
            emitter.completeWithError(ex);
        }
        return emitter;
    }

    @Scheduled(fixedDelayString = "${logviewer.poll-interval-ms:1000}")
    void pollAndBroadcast() {
        if (emitters.isEmpty()) {
            return;
        }
        try {
            List<String> lines = reader.readNewLines();
            for (String line : lines) {
                for (SseEmitter emitter : emitters) {
                    try {
                        emitter.send(SseEmitter.event().name("log").data(line));
                    } catch (IOException ex) {
                        emitters.remove(emitter);
                    }
                }
            }
        } catch (IOException ex) {
            log.error("Log polling failed", ex);
        }
    }

    @PreDestroy
    void shutdown() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}
