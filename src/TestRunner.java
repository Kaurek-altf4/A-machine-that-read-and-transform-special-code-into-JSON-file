import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TestRunner {
  private TestRunner() {
  }

  private static final List<String[]> OK_CASES = new ArrayList<>();
  private static final List<String[]> ERR_CASES = new ArrayList<>();

  private static void ok(String name, String in, String expected) {
    OK_CASES.add(new String[] { name, in, expected });
  }

  private static void err(String name, String in) {
    ERR_CASES.add(new String[] { name, in });
  }

  private static String norm(String s) {
    return s.replaceAll("\\s+", "");
  }

  public static void run() {
    buildTests();
    System.out.println("<=== ЗАПУСК ТЕСТОВ ===>");

    int pass = runOkTests();
    pass += runErrorTests();

    System.out.println("ИТОГО: PASS=" + pass + ", FAIL=" + (OK_CASES.size() + ERR_CASES.size() - pass));
    if (pass != OK_CASES.size() + ERR_CASES.size())
      System.exit(1);
  }

  private static int runOkTests() {
    int pass = 0;
    for (String[] c : OK_CASES) {
      if (runSingleOkTest(c))
        pass++;
    }
    return pass;
  }

  private static boolean runSingleOkTest(String[] c) {
    String name = c[0], in = c[1], exp = c[2];
    try {
      String act = ConfigProcessor.process(in).trim();
      printTestCase(name, in, act);
      if (norm(act).equals(norm(exp))) {
        System.out.println("Статус: [PASS]\n");
        return true;
      }
      System.out.println("Статус: [FAIL]\nОжидалось:\n" + exp + "\n");
      return false;
    } catch (Exception e) {
      System.out.println("[FAIL] " + name + " — исключение: " + e.getMessage() + "\n");
      return false;
    }
  }

  private static void printTestCase(String name, String in, String act) {
    System.out.println("ТЕСТ: " + name);
    System.out.println("--- Входные данные (.txt) ---");
    System.out.println(in.trim());
    System.out.println("--- Полученный JSON ---");
    System.out.println(act);
  }

  private static int runErrorTests() {
    int pass = 0;
    for (String[] c : ERR_CASES) {
      if (runSingleErrorTest(c))
        pass++;
    }
    return pass;
  }

  private static boolean runSingleErrorTest(String[] c) {
    String name = c[0], in = c[1];
    try {
      ConfigProcessor.process(in);
      System.out.println("[FAIL] " + name + " — ожидалась ошибка, но её нет\n");
      return false;
    } catch (ParseException e) {
      System.out.println("ТЕСТ: " + name);
      System.out.println("--- Входные данные (с ошибкой) ---");
      System.out.println(in.trim());
      System.out.println("Статус: [PASS]");
      System.out.println("Выдана ошибка: " + e.getMessage() + "\n");
      return true;
    }
  }

  private static void loadConfigTest(String name) {
    try {
      String cfg = Files.readString(Path.of("tests", name + ".txt"));
      String json = Files.readString(Path.of("tests", name + ".expected.json"));
      ok(name, cfg, json);
    } catch (IOException e) {
      System.err.println("Не удалось прочитать файлы для теста: " + name + " (" + e.getMessage() + ")");
    }
  }

  private static void buildTests() {
    loadConfigTest("server");
    loadConfigTest("game");
    loadConfigTest("app");

    err("unknown constant", "a: @[nope]\n");
    err("self cycle", "a: @[a]\n");
    err("mutual cycle", "a: @[b]\nb: @[a]\n");
    err("missing semicolon", "d: begin x := 0b1 end\n");
    err("missing end", "d: begin x := 0b1;\n");
    err("missing colon", "a 0b1\n");
    err("bad number", "a: 0b\n");
    err("bad character", "a: 0b1 $\n");
    err("duplicate constant", "a: 0b1\na: 0b10\n");
    err("duplicate key", "d: begin x := 0b1; x := 0b10; end\n");
    err("missing rbracket", "a: @[b\nb: 0b1\n");
  }
}
