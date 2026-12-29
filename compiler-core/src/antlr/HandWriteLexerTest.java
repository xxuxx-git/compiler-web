package antlr;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class HandWriteLexerTest {
    public static void main(String[] args) throws IOException {
        Path path = Path.of("src/antlr/WriteLexerTest.txt");
        String str= Files.readString(path);
        HandWriteLexer lexer=new HandWriteLexer(str);
        MyToken token=lexer.nextToken();
        while (!token.type.equals("EOF")) {
            if (!token.type.equals("WS")) {
                System.out.println(token.type + "," + token.text);

            }
            token = lexer.nextToken();
        }
    }
}
