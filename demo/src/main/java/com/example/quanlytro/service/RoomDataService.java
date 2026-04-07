package com.example.quanlytro.service;

import com.example.quanlytro.model.Room;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class RoomDataService {

    private static final RoomDataService INSTANCE = new RoomDataService();
    private static final String RESOURCE_PATH = "/data/rooms.json";
    private static final String FILE_NAME = "rooms.json";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path dataFile = Path.of(System.getProperty("user.dir"), FILE_NAME);
    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private boolean loaded;

    private RoomDataService() {}

    public static RoomDataService getInstance() {
        return INSTANCE;
    }

    public synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loadData();
        loaded = true;
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public synchronized void loadData() {
        try {
            if (Files.isRegularFile(dataFile)) {
                try (Reader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
                    rooms.setAll(fromJson(reader));
                }
            } else {
                try (InputStream in = RoomDataService.class.getResourceAsStream(RESOURCE_PATH)) {
                    if (in == null) {
                        rooms.clear();
                        return;
                    }
                    try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                        rooms.setAll(fromJson(reader));
                    }
                    save();
                }
            }
        } catch (IOException e) {
            rooms.clear();
        }
    }

    public synchronized void save() {
        try {
            String json = gson.toJson(new ArrayList<>(rooms));
            Files.writeString(dataFile, json, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // giao diện vẫn chạy; có thể mở rộng log sau
        }
    }

    private List<Room> fromJson(Reader reader) {
        Type listType = new TypeToken<List<Room>>() {}.getType();
        List<Room> list = gson.fromJson(reader, listType);
        return list != null ? list : new ArrayList<>();
    }
}
