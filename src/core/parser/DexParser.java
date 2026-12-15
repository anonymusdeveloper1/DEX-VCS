package core.parser;

import exceptions.DexException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DexParser implements Parser{

    public static String END_LINE = ";";

    @Override
    public String serialize(Map<String, String> map) {
        return map.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue() + END_LINE)
                .collect(Collectors.joining());
    }

    @Override
    public Map<String, String> deserialize(String data) {
        return Arrays.stream(data.split(END_LINE))
                .filter(pair -> !pair.trim().isBlank())
                .map(pair -> {
                    String[] keyPair = pair.split("=", 2);
                    if (keyPair.length != 2){
                        throw new DexException("Invalid key pair value: " + pair);
                    }
                    String key = keyPair[0];
                    String value = keyPair[1];
                    return Map.entry(key, value);
                }).collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> second,
                        LinkedHashMap::new
                ));
    }
}
