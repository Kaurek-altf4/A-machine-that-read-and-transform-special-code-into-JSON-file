public class Lexer {
  private final String src;
  private int pos = 0, line = 1, col = 1;

  public Lexer(String src) {
    this.src = src;
  }

  private char peek() {
    return pos < src.length() ? src.charAt(pos) : '\0';
  }

  private char peek2() {
    return pos + 1 < src.length() ? src.charAt(pos + 1) : '\0';
  }

  private char advance() {
    char c = src.charAt(pos++);
    if (c == '\n') {
      line++;
      col = 1;
    } else
      col++;
    return c;
  }

  private void skipWsAndComments() {
    while (pos < src.length()) {
      char c = src.charAt(pos);
      if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
        advance();
      } else if (c == '\'') {
        while (pos < src.length() && src.charAt(pos) != '\n')
          advance();
      } else {
        break;
      }
    }
  }

  public Token next() {
    skipWsAndComments();
    if (pos >= src.length())
      return new Token(Token.Type.EOF, null, line, col);

    int sl = line, sc = col;
    Token punct = tryPunctuation(sl, sc);
    if (punct != null)
      return punct;

    char c = src.charAt(pos);
    if (c == '0' && (peek2() == 'b' || peek2() == 'B'))
      return readBinaryNumber(sl, sc);
    if (Character.isLetter(c))
      return readName(sl, sc);

    throw new ParseException("Неожиданный символ '" + c + "' (строка " + sl + ", столбец " + sc + ")");
  }

  private Token tryPunctuation(int sl, int sc) {
    char c = src.charAt(pos);
    if (c == ':' && peek2() == '=') {
      advance();
      advance();
      return new Token(Token.Type.ASSIGN, ":=", sl, sc);
    }
    switch (c) {
      case ':':
        advance();
        return new Token(Token.Type.COLON, ":", sl, sc);
      case ';':
        advance();
        return new Token(Token.Type.SEMICOLON, ";", sl, sc);
      case ']':
        advance();
        return new Token(Token.Type.RB, "]", sl, sc);
      case '@':
        if (peek2() == '[') {
          advance();
          advance();
          return new Token(Token.Type.AT_LB, "@[", sl, sc);
        }
        return null;
      default:
        return null;
    }
  }

  private Token readBinaryNumber(int sl, int sc) {
    advance();
    advance();
    int start = pos;
    while (pos < src.length() && (src.charAt(pos) == '0' || src.charAt(pos) == '1')) {
      advance();
    }
    if (pos == start) {
      throw new ParseException("Ожидались двоичные цифры после '0b' (строка " + sl + ", столбец " + sc + ")");
    }
    String digits = src.substring(start, pos);
    Token t = new Token(Token.Type.NUMBER, "0b" + digits, sl, sc);
    t.numValue = Long.parseLong(digits, 2);
    return t;
  }

  private Token readName(int sl, int sc) {
    int start = pos;
    while (pos < src.length() && Character.isLetterOrDigit(src.charAt(pos))) {
      advance();
    }
    String name = src.substring(start, pos);
    if (name.equals("begin"))
      return new Token(Token.Type.BEGIN, name, sl, sc);
    if (name.equals("end"))
      return new Token(Token.Type.END, name, sl, sc);
    return new Token(Token.Type.NAME, name, sl, sc);
  }
}
