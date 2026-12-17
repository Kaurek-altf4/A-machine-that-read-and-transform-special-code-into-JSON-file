import java.nio.charset.StandardCharsets;

public class ConfigTool {
  public static void main(String[] args) {
    if (args.length > 0 && args[0].equals("--test")) {
      TestRunner.run();
      return;
    }
    try {
      String src = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
      System.out.print(ConfigProcessor.process(src));
    } catch (ParseException e) {
      System.err.println("Синтаксическая ошибка: " + e.getMessage());
      System.exit(1);
    } catch (Exception e) {
      System.err.println("Ошибка: " + e.getMessage());
      System.exit(2);
    }
  }
}
