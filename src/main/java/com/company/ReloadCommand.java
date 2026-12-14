package com.company;

import java.util.List;

// Команда "загрузить новую схему"
public class ReloadCommand implements Command {
    private final List<String> schemaLines;

    public ReloadCommand(List<String> schemaLines) {
        this.schemaLines = schemaLines;
    }

    @Override
    public String execute() {
        try {
            Executor.getInstance().reload(schemaLines);
            return null;
        } catch (RuntimeException e) {
            return "Неверная схема: " + e.getMessage();
        }
    }
}
