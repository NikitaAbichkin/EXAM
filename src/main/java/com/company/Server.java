package com.company;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Server {
    static void main() throws IOException {
        Executor.getInstance().reload("rules.txt");

        try (ServerSocket server = new ServerSocket(5000)) {
            while (true) {
                Socket socket = server.accept();               // ждём нового клиента
                new Thread(() -> handle(socket)).start();      // отдали его потоку
            }                                                   // и сразу ждём следующего
        }
    }
    static void sendState(PrintWriter out, ClientProcess process) {
        out.println("Текущий этап "+ process.getCurrent());

        Map<String, Integer> doings = process.getActions();

        for(Map.Entry<String,Integer> entry: doings.entrySet()){
            String action =  entry.getKey();
            Integer  nextStep  = entry.getValue();
            out.println("возможные действия:"+action+"-"+nextStep);

        }
        out.println("END");
    }

    static void handle(Socket socket) {
        Executor executor = Executor.getInstance();

        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            ClientProcess process = executor.newProcess();     // у каждого клиента свой

            while (true) {
                sendState(out, process);

                String event = in.readLine();
                if (event == null) break;                      // клиент ушёл

                event = event.trim();
                Command command;
                if (event.equals("reload")) {                  // дальше идут строки схемы до ENDSCHEMA
                    List<String> lines = new ArrayList<>();
                    String l;
                    while ((l = in.readLine()) != null && !l.equals("ENDSCHEMA")) {
                        lines.add(l);
                    }
                    command = new ReloadCommand(lines);
                } else {
                    command = new WorkCommand(process, event);
                }
                command.execute(out);
            }
        } catch (IOException e) {
            System.out.println("Клиент отвалился: " + e.getMessage());
        }
    }

}