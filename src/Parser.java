import java.util.LinkedHashMap;

public class Parser {
  private final Lexer lex;
  private Token cur;

  public Parser(Lexer l) {
    this.lex = l;
    this.cur = l.next();
  }

  private void nextTok() {
    cur = lex.next();
  }

  private void expect(Token.Type t, String what) {
    if (cur.type != t)
      throw new ParseException("Ожидалось " + what + ", получено " + cur +
          " (строка " + cur.line + ", столбец " + cur.col + ")");
    nextTok();
  }

  public LinkedHashMap<String, ValueNode> parseProgram() {
    LinkedHashMap<String, ValueNode> result = new LinkedHashMap<>();
    while (cur.type != Token.Type.EOF) {
      if (cur.type != Token.Type.NAME)
        throw new ParseException("Ожидалось имя константы (строка " + cur.line + ", столбец " + cur.col + ")");
      String name = cur.text;
      nextTok();
      expect(Token.Type.COLON, "':'");
      ValueNode v = parseValue();
      if (result.containsKey(name))
        throw new ParseException("Повторное объявление константы '" + name + "'");
      result.put(name, v);
    }
    return result;
  }

  private ValueNode parseValue() {
    switch (cur.type) {
      case NUMBER: {
        NumberNode n = new NumberNode(cur.numValue);
        nextTok();
        return n;
      }
      case BEGIN: {
        nextTok();
        DictNode d = new DictNode();
        while (cur.type != Token.Type.END) {
          if (cur.type != Token.Type.NAME)
            throw new ParseException("Ожидалось имя в словаре (строка " + cur.line + ", столбец " + cur.col + ")");
          String key = cur.text;
          nextTok();
          expect(Token.Type.ASSIGN, "':='");
          ValueNode v = parseValue();
          expect(Token.Type.SEMICOLON, "';'");
          if (d.entries.containsKey(key))
            throw new ParseException("Повторный ключ '" + key + "' в словаре");
          d.entries.put(key, v);
        }
        expect(Token.Type.END, "'end'");
        return d;
      }
      case AT_LB: {
        nextTok();
        if (cur.type != Token.Type.NAME)
          throw new ParseException("Ожидалось имя после '@[' (строка " + cur.line + ", столбец " + cur.col + ")");
        String name = cur.text;
        nextTok();
        expect(Token.Type.RB, "']'");
        return new RefNode(name);
      }
      default:
        throw new ParseException("Ожидалось значение, получено " + cur +
            " (строка " + cur.line + ", столбец " + cur.col + ")");
    }
  }
}
