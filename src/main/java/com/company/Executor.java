package com.company;

import java.io.IOException;
import java.util.List;

// Паттерн Singleton: на весь сервер один исполнитель с одной актуальной схемой
public class Executor {
    private static final Executor INSTANCE = new Executor();

    // Базовая машина: новые клиенты получают её клоны.
    // volatile: после reload все потоки сразу видят новую машину
    private volatile ClientProcess base;

    private Executor() {
    }

    public static Executor getInstance() {
        return INSTANCE;
    }

    // Загрузить схему из файла
    public void reload(String path) throws IOException {
        base = new ClientProcess(Rules.FarbicSchemaMethod(path));
    }

    // Загрузить схему из строк (пришли с фронта).
    // Старые процессы держат старый Rules и живут по старой схеме (паттерн "душитель")
    public void reload(List<String> lines) {
        base = new ClientProcess(Rules.parse(lines));
    }

    // Новый процесс = клон базовой машины
    public ClientProcess newProcess() {
        return base.copy();
    }

    // synchronized по процессу: два запроса одного клиента не перемешаются
    public boolean work(ClientProcess process, String event) {
        synchronized (process) {
            return process.work(event);
        }
    }
}
