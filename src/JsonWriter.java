import java.util.Map;

public final class JsonWriter {
  private JsonWriter() {
  }

  public static void write(ValueNode v, StringBuilder sb, int indent) {
    if (v instanceof NumberNode) {
      sb.append(((NumberNode) v).value);
    } else if (v instanceof DictNode) {
      DictNode d = (DictNode) v;
      if (d.entries.isEmpty()) {
        sb.append("{}");
        return;
      }
      sb.append("{\n");
      int i = 0;
      for (Map.Entry<String, ValueNode> e : d.entries.entrySet()) {
        pad(sb, indent + 2);
        sb.append('"').append(escape(e.getKey())).append("\": ");
        write(e.getValue(), sb, indent + 2);
        if (++i < d.entries.size())
          sb.append(',');
        sb.append('\n');
      }
      pad(sb, indent);
      sb.append('}');
    } else {
      throw new IllegalStateException("Неизвестный тип узла: " + v);
    }
  }

  private static void pad(StringBuilder sb, int n) {
    for (int i = 0; i < n; i++)
      sb.append(' ');
  }

  private static String escape(String s) {
    StringBuilder sb = new StringBuilder();
    for (char c : s.toCharArray()) {
      switch (c) {
        case '"':
          sb.append("\\\"");
          break;
        case '\\':
          sb.append("\\\\");
          break;
        case '\n':
          sb.append("\\n");
          break;
        case '\t':
          sb.append("\\t");
          break;
        case '\r':
          sb.append("\\r");
          break;
        default:
          sb.append(c);
      }
    }
    return sb.toString();
  }
}
