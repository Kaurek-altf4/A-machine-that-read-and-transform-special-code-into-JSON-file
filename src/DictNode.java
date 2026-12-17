import java.util.LinkedHashMap;

public class DictNode implements ValueNode {
  public final LinkedHashMap<String, ValueNode> entries = new LinkedHashMap<>();
}
