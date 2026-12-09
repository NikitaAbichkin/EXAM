package com.company;

import java.io.PrintWriter;
import java.util.List;

public class ReloadCommand implements Command {
    private final List<String> schemaLines;

    public ReloadCommand(List<String> schemaLines) {
        this.schemaLines = schemaLines;
    }

    @Override
    public void execute(PrintWriter out) {
        try {
            Executor.getInstance().reload(schemaLines);
            out.println("Схема перезагружена, она действует для новых клиентов");
        } catch (RuntimeException e) {
            out.println("Неверная схема: " + e);
        }
    }
}
