package com.github.loki4j.testkit.dummy;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record StringPayload(Map<String, List<StringLogRecord>> data) {

    public static final String LABELS_MESSAGE_SEPARATOR = " %%% ";

    public static StringPayload parse(String input) {
        Map<String, List<StringLogRecord>> data = new HashMap<>();
        var lines = input.split("\n");
        for (String line : lines) {
            var pair = line.split(LABELS_MESSAGE_SEPARATOR);
            var recs = data.computeIfAbsent(pair[0], x -> new ArrayList<>());
            recs.add(new StringLogRecord(pair[2], pair[1]));
        }
        return new StringPayload(data);
    }

    public static StringPayload parse(byte[] input) {
        return parse(new String(input, StandardCharsets.UTF_8));
    }

    public static StringPayload parse(byte[] input, Charset charset) {
        return parse(new String(input, charset));
    }

    public static StringPayloadBuilder builder() {
        return new StringPayloadBuilder();
    }

    public static class StringPayloadBuilder {
        private Map<String, List<StringLogRecord>> data = new HashMap<>();
        public StringPayloadBuilder stream(Map<String, String> stream, String... records) {
            var recs = data.computeIfAbsent(stream.toString(), x -> new ArrayList<>());
            recs.addAll(Arrays.asList(records).stream()
                    .map(r -> StringLogRecord.of(r, Map.of()))
                    .collect(Collectors.toList())
            );
            return this;
        }
        public StringPayloadBuilder streamWithMeta(Map<String, String> stream, StringLogRecord... records) {
            var recs = data.computeIfAbsent(stream.toString(), x -> new ArrayList<>());
            recs.addAll(Arrays.asList(records));
            return this;
        }
        public StringPayload build() {
            return new StringPayload(data);
        }
    }

    public record StringLogRecord(String line, String metadata) {
        public static StringLogRecord of(String line, Map<String, String> metadataKvp) {
            return new StringLogRecord(line, metadataKvp.toString());
        }
    }
}
