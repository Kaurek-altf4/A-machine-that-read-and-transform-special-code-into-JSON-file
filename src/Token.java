public class Token {
  public enum Type {
    NAME, NUMBER, BEGIN, END, COLON, ASSIGN, SEMICOLON, AT_LB, RB, EOF
  }

  public final Type type;
  public final String text;
  public long numValue;
  public final int line, col;

  public Token(Type t, String text, int line, int col) {
    this.type = t;
    this.text = text;
    this.line = line;
    this.col = col;
  }

  @Override
  public String toString() {
    return type + (text != null ? "('" + text + "')" : "");
  }
}
