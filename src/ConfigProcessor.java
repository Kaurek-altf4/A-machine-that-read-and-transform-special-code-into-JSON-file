import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfigProcessor {
  private ConfigProcessor() {
  }

  public static String process(String src) {
    Parser p = new Parser(new Lexer(src));
    LinkedHashMap<String, ValueNode> consts = p.parseProgram();

    LinkedHashMap<String, ValueNode> resolved = new LinkedHashMap<>();
    for (Map.Entry<String, ValueNode> e : consts.entrySet()) {
      Deque<String> stack = new ArrayDeque<>();
      stack.push(e.getKey());
      resolved.put(e.getKey(), ConstResolver.resolve(e.getValue(), consts, stack));
    }

    DictNode root = new DictNode();
    root.entries.putAll(resolved);

    StringBuilder sb = new StringBuilder();
    JsonWriter.write(root, sb, 0);
    sb.append('\n');
    return sb.toString();
  }
}
