package com.company;

import java.io.PrintWriter;

public class WorkCommand implements Command {
    private final ClientProcess process;
    private final String event;

    public WorkCommand(ClientProcess process, String event) {
        this.process = process;
        this.event = event;
    }

    @Override
    public void execute(PrintWriter out) {
        if (!Executor.getInstance().work(process, event)) {
            out.println("Такого  действия нет");
        }
    }
}
