package com.company;

import java.io.IOException;
import java.util.List;

// Паттерн Singleton: на весь сервер один исполнитель с одной актуальной схемой
public class Executor {
    private static final Executor INSTANCE = new Executor();

    // Базовая машина (прототип): клиенты получают её клоны.
    // volatile: после reload все потоки сразу видят новую машину
    private volatile ClientProcess base;

    private Executor() {
    }

    public static Executor getInstance() {
        return INSTANCE;
    }

    // Загружает схему из файла. Старый объект Rules не меняется,
    // поэтому уже запущенные процессы живут по старой схеме (душитель)
    public void reload(String path) throws IOException {
        base = new ClientProcess(Rules.readFile(path));
    }

    // Схема пришла от клиента строками
    public void reload(List<String> lines) {
        base = new ClientProcess(Rules.parse(lines));
    }

    // Новый процесс = клон базовой машины
    public ClientProcess newProcess() {
        return base.copy();
    }

    public boolean work(ClientProcess process, String event) {
        synchronized (process) {
            return process.work(event);
        }
    }
}
