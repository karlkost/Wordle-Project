package main.wordle;

import java.io.File;

public interface GameStatistics {

    void clearStats();

    void saveStats(File file);
}
