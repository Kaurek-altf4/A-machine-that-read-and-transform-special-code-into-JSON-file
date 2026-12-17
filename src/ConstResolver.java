import java.util.Deque;
import java.util.Map;

public final class ConstResolver {
  private ConstResolver() {
  }

  public static ValueNode resolve(ValueNode v, Map<String, ValueNode> consts, Deque<String> stack) {
    if (v instanceof RefNode) {
      RefNode r = (RefNode) v;
      if (stack.contains(r.name))
        throw new ParseException("Циклическая ссылка на константу '" + r.name + "'");
      ValueNode target = consts.get(r.name);
      if (target == null)
        throw new ParseException("Неизвестная константа '" + r.name + "'");
      stack.push(r.name);
      try {
        return resolve(target, consts, stack);
      } finally {
        stack.pop();
      }
    }
    if (v instanceof DictNode) {
      DictNode src = (DictNode) v;
      DictNode out = new DictNode();
      for (Map.Entry<String, ValueNode> e : src.entries.entrySet())
        out.entries.put(e.getKey(), resolve(e.getValue(), consts, stack));
      return out;
    }
    return v;
  }
}
