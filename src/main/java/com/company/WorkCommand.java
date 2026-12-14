package com.company;

// Команда "выполнить событие в процессе"
public class WorkCommand implements Command {
    private final ClientProcess process;
    private final String event;

    public WorkCommand(ClientProcess process, String event) {
        this.process = process;
        this.event = event;
    }

    @Override
    public String execute() {
        if (!Executor.getInstance().work(process, event)) {
            return "Такого события нет: " + event;
        }
        return null;
    }
}
