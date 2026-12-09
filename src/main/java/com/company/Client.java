package com.company;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Client {
    static void main() {
        try (Socket socket = new Socket("localhost", 5000);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            Scanner scanner = new Scanner(System.in);
            String line;

            while (true) {
                // слушаем сервер до END, собираем всё сообщение целиком
                List<String> screen = new ArrayList<>();
                while ((line = in.readLine()) != null && !line.equals("END")) {
                    screen.add(line);
                }
                if (line == null) break;

                // "обновляем страницу": очищаем экран и рисуем состояние заново
                System.out.print("\033[H\033[2J");
                System.out.println("==============================");
                for (String l : screen) {
                    System.out.println(l);
                }
                System.out.println("==============================");
                System.out.println("(reload <файл> - загрузить новую схему)");

                // отправляем команду
                while (true) {
                    String input = scanner.nextLine().trim();

                    if (input.startsWith("reload ")) {          // reload rules2.txt
                        try {
                            // файл читаем у себя и отправляем серверу его содержимое
                            List<String> lines = Files.readAllLines(Path.of(input.substring(7).trim()));
                            out.println("reload");
                            for (String l : lines) {
                                out.println(l);
                            }
                            out.println("ENDSCHEMA");
                            break;
                        } catch (IOException e) {
                            System.out.println("Не удалось прочитать файл: " + e);
                        }
                    } else {
                        out.println(input);
                        break;
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
