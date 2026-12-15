package core.parser;

import java.nio.file.Path;
import java.util.Map;

public interface Parser {
    String serialize(Map<String, String> map);
    Map<String, String> deserialize(String data);
}
