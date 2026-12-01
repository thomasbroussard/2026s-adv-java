package fr.epita.training.exam;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.epita.exam.datamodel.Competitor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class TestJackson {

    @Test
    public void test() throws IOException, URISyntaxException {
        ObjectMapper mapper = new ObjectMapper();
        String content = Files.readString(Path.of(TestJackson.class.getResource("/2.json").toURI()));

       // File file = new File("myFolder").listFiles();
       // file.getName().endsWith(".json");
        //TODO should be replaced by File.listFiles()
        Files.walkFileTree(Path.of("/tmp"), new FileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                return null;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String content = Files.readString(file);

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException {
                return null;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                return null;
            }
        });

        Competitor competitor = mapper.readValue(content, Competitor.class);
        Assertions.assertEquals("Luxembourg", competitor.getCountry());

        String output = mapper.writeValueAsString(competitor);

        File file = File.createTempFile(output, ".json");

        Files.writeString(file.toPath(), output);
        Assertions.assertTrue(file.exists());
        Assertions.assertTrue(Files.readString(file.toPath()).contains("Luxembourg"));

        file.delete();
    }
}
