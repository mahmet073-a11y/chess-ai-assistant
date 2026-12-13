
package com.chessassistant.training;

import android.content.Context;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class StockfishEngine {

    public static String bestMove(Context context, String fen) {
        Process process = null;

        try {
            String path = context.getApplicationInfo()
                    .nativeLibraryDir + "/libstockfish.so";

            process = new ProcessBuilder(path)
                    .redirectErrorStream(true)
                    .start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(process.getOutputStream()));

            send(writer, "uci");

            String line;
            boolean ready = false;
            long deadline = System.currentTimeMillis() + 5000;

            while (System.currentTimeMillis() < deadline
                    && (line = reader.readLine()) != null) {
                if (line.equals("uciok")) {
                    ready = true;
                    break;
                }
            }

            if (!ready) return "Motor başlatılamadı";

            send(writer, "setoption name Threads value 1");
            send(writer, "setoption name Hash value 16");
            send(writer, "setoption name MultiPV value 2");
            send(writer, "isready");

            while ((line = reader.readLine()) != null) {
                if (line.equals("readyok")) break;
            }

            send(writer, "position fen " + fen);
            send(writer, "go movetime 900");

            String best = null;
            String second = null;

            while ((line = reader.readLine()) != null) {

                if (line.startsWith("info ")) {
                    String[] parts = line.split("\\s+");

                    int pvIndex = 1;
                    int pvAt = -1;

                    for (int i = 0; i < parts.length; i++) {
                        if (parts[i].equals("multipv")
                                && i + 1 < parts.length) {
                            try {
                                pvIndex = Integer.parseInt(parts[i + 1]);
                            } catch (Exception ignored) {}
                        }

                        if (parts[i].equals("pv")) {
                            pvAt = i + 1;
                            break;
                        }
                    }

                    if (pvAt >= 0 && pvAt < parts.length) {
                        if (pvIndex == 1) best = parts[pvAt];
                        if (pvIndex == 2) second = parts[pvAt];
                    }
                }

                if (line.startsWith("bestmove ")) {
                    String[] parts = line.split("\\s+");

                    if (parts.length < 2 ||
                            parts[1].equals("(none)")) {
                        return "Hamle bulunamadı";
                    }

                    if (best == null) best = parts[1];

                    return second == null
                            ? best
                            : best + "|" + second;
                }
            }

            return "Motor yanıt vermedi";

        } catch (Exception e) {
            return "Stockfish hatası: " + e.getMessage();
        } finally {
            if (process != null) {
                try {
                    process.getOutputStream().close();
                    if (!process.waitFor(200, TimeUnit.MILLISECONDS)) {
                        process.destroyForcibly();
                    }
                } catch (Exception ignored) {
                    process.destroyForcibly();
                }
            }
        }
    }

    private static void send(BufferedWriter writer, String command)
            throws IOException {
        writer.write(command);
        writer.newLine();
        writer.flush();
    }
}
