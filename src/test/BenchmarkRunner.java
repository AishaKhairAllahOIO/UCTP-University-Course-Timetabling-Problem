package test;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.nio.charset.StandardCharsets;

public class BenchmarkRunner {
    private static final int TIME_LIMIT_SECONDS = 10;
    private static final int[][] CASES = {
            {1, 1}, {2, 2}, {3, 4}, {3, 6}, {3, 8}, {4, 8}, {5, 10}
    };

    public static void main(String[] args) throws Exception {
        File folder = new File("src/test/results-tests");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("Cannot create results folder");
        }
        String java = new File(System.getProperty("java.home"),
                "bin" + File.separator + "java").getAbsolutePath();
        String classpath = System.getProperty("java.class.path");
        for (int i = 0; i < CASES.length; i++) {
            int[] c = CASES[i];
            String[] names = {"T1", "T2", "T3", "T3.5", "T3.7", "T4", "T5"};
            String name = names[i];
            File log = new File(folder, name + ".txt");
            System.out.println("\n" + name + " - " + c[0] + " courses, "
                    + c[1] + " groups, 9 periods/day, " + (c[0] * (c[1] + 1)) + " activities");
            Process process = new ProcessBuilder(
                    java,
                    "-Dfile.encoding=UTF-8",
                    "-Dstdout.encoding=UTF-8",
                    "-Dstderr.encoding=UTF-8",
                    "-cp",
                    classpath,
                    "test.BenchmarkCase",
                    String.valueOf(c[0]),
                    String.valueOf(c[1])
            )
                    .redirectErrorStream(true)
                    .redirectOutput(log)
                    .start();
            boolean finished = process.waitFor(TIME_LIMIT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                process.waitFor();
            }
            List<String> lines = Files.readAllLines(
                    log.toPath(),
                    StandardCharsets.UTF_8
            );            if (!finished) {
                System.out.println("Status: TIMEOUT (" + TIME_LIMIT_SECONDS + " s)");
                for (String line : lines) {
                    if (line.startsWith("Total domain")) System.out.println(line);
                }
                for (int j = lines.size() - 1; j >= 0; j--) {
                    if (lines.get(j).startsWith("Progress:")) {
                        System.out.println(lines.get(j));
                        break;
                    }
                }
            } else {
                System.out.println("Status: " + (process.exitValue() == 0 ? "COMPLETED" : "ERROR"));
                for (String line : lines) {
                    if (!line.startsWith("Progress:") && !line.contains(" - ")) {
                        System.out.println(line);
                    }
                }
            }
            System.out.println("Log: " + log.getPath());
        }
    }
}
