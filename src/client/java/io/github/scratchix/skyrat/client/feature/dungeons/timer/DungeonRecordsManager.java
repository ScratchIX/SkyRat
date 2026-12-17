
package io.github.scratchix.skyrat.client.feature.dungeons.timer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DungeonRecordsManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path RECORDS_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyrat")
            .resolve("dungeon_records.json");

    private static final Path TEMP_RECORDS_PATH =
            RECORDS_PATH.resolveSibling("dungeon_records.json.tmp");

    private final Map<DungeonFloor, DungeonRecords> records =
            new EnumMap<>(DungeonFloor.class);

    public DungeonRecordsManager() {
        initializeDefaults();

        if (Files.exists(RECORDS_PATH)) {
            load();
        } else {
            save();
        }
    }

    private void initializeDefaults() {
        for (DungeonFloor floor : DungeonFloor.values()) {
            records.put(floor, new DungeonRecords(floor));
        }
    }

    public DungeonRecords getRecords(DungeonFloor floor) {
        if (floor == null) {
            throw new IllegalArgumentException("Floor cannot be null");
        }

        return records.get(floor);
    }

    public Map<DungeonFloor, DungeonRecords> getAllRecords() {
        return Map.copyOf(records);
    }

    public boolean recordCompletedRun(DungeonRun run) {
        if (run == null || !run.isComplete()) {
            return false;
        }

        DungeonRecords floorRecords = records.get(run.getFloor());

        if (floorRecords == null) {
            return false;
        }

        boolean improved = floorRecords.updateFromRun(run);

        if (improved) {
            save();
        }

        return improved;
    }

    public void save() {
        RecordsData data = new RecordsData();

        for (Map.Entry<DungeonFloor, DungeonRecords> entry
                : records.entrySet()) {

            DungeonRecords floorRecords = entry.getValue();
            FloorRecordData floorData = new FloorRecordData();

            floorData.totalPersonalBestNanos =
                    floorRecords.getTotalPersonalBestNanos();

            for (Map.Entry<DungeonStage, Long> stageEntry
                    : floorRecords.getStagePersonalBestsNanos().entrySet()) {

                floorData.stagePersonalBests.put(
                        stageEntry.getKey().name(),
                        stageEntry.getValue()
                );
            }

            data.floors.put(entry.getKey().name(), floorData);
        }

        try {
            Files.createDirectories(RECORDS_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(TEMP_RECORDS_PATH)) {
                GSON.toJson(data, writer);
            }

            try {
                Files.move(
                        TEMP_RECORDS_PATH,
                        RECORDS_PATH,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(
                        TEMP_RECORDS_PATH,
                        RECORDS_PATH,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException exception) {
            System.err.println(
                    "[SkyRat] Failed to save dungeon records: "
                            + exception.getMessage()
            );
        }
    }

    private void load() {
        try (Reader reader = Files.newBufferedReader(RECORDS_PATH)) {
            RecordsData data = GSON.fromJson(reader, RecordsData.class);

            if (data == null || data.floors == null) {
                return;
            }

            for (Map.Entry<String, FloorRecordData> entry
                    : data.floors.entrySet()) {

                DungeonFloor floor;

                try {
                    floor = DungeonFloor.valueOf(entry.getKey());
                } catch (IllegalArgumentException exception) {
                    continue;
                }

                FloorRecordData floorData = entry.getValue();

                if (floorData == null) {
                    continue;
                }

                DungeonRecords floorRecords = records.get(floor);

                if (floorRecords == null) {
                    continue;
                }

                if (floorData.totalPersonalBestNanos >= 0L) {
                    floorRecords.setTotalPersonalBestNanos(
                            floorData.totalPersonalBestNanos
                    );
                }

                if (floorData.stagePersonalBests == null) {
                    continue;
                }

                for (Map.Entry<String, Long> stageEntry
                        : floorData.stagePersonalBests.entrySet()) {

                    DungeonStage stage;
                    Long time = stageEntry.getValue();

                    if (time == null || time < 0L) {
                        continue;
                    }

                    try {
                        stage = DungeonStage.valueOf(stageEntry.getKey());
                    } catch (IllegalArgumentException exception) {
                        continue;
                    }

                    if (!floorRecords.getStagePersonalBestsNanos()
                            .containsKey(stage)) {
                        continue;
                    }

                    floorRecords.setStagePersonalBestNanos(stage, time);
                }
            }
        } catch (Exception exception) {
            System.err.println(
                    "[SkyRat] Failed to load dungeon records: "
                            + exception.getMessage()
            );
        }
    }

    private static final class RecordsData {
        private Map<String, FloorRecordData> floors = new LinkedHashMap<>();
    }

    private static final class FloorRecordData {
        private long totalPersonalBestNanos =
                DungeonRecords.INITIAL_PERSONAL_BEST_NANOS;

        private Map<String, Long> stagePersonalBests =
                new LinkedHashMap<>();
    }
}
