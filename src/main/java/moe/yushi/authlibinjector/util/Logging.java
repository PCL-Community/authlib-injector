/*
 * Copyright (C) 2022  Haowei Wen <yushijinhun@gmail.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package moe.yushi.authlibinjector.util;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;
import static moe.yushi.authlibinjector.util.Logging.Level.*;

import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedList;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import moe.yushi.authlibinjector.Config;

/**
 * 轻量日志记录工具。
 * <p>
 * - 默认输出到 System.err；
 * - 可选写入当前工作目录下的文件 authlib-injector.log（可通过 -Dauthlibinjector.noLogFile 禁用）；
 * - 支持按 Level 过滤 DEBUG 日志（由 Config.verboseLogging 控制）。
 */
@SuppressWarnings("SynchronizeOnNonFinalField")
public final class Logging {
	private Logging() {}

	private static final Pattern CONTROL_CHARACTERS_FILTER = Pattern.compile("[\\p{Cc}&&[^\r\n\t]]");
    private static final int MAX_FILE_COUNT = 5;
    private static final int MAX_FILE_SIZE = 10485760;
    private static final String DIRECTORY = "logs";
    private static final String FILE_NAME_FORMAT = "authlib-injector-%s.log";

	private static final PrintStream out = System.err;
    private static final boolean isFileEnabled;

    private static final Path logDirectory = PathUtils.getChild(DIRECTORY);
    private static final SimpleDateFormat timestampFormat = new SimpleDateFormat("yyyyMMdd-HHmmssSSS");
    private static final LinkedList<Path> logFiles = new LinkedList<>();
    private static FileChannel currentFile;

    static {
        isFileEnabled = System.getProperty("authlibinjector.noLogFile") == null;
        if (isFileEnabled) {
            // create log directory
            try {
                Files.createDirectories(logDirectory);
            } catch (IOException e) {
                log(ERROR, "Failed to create log directory: " + logDirectory, e);
            }
            // clean up old files
            try (Stream<Path> oldLogs = Files.list(logDirectory)) {
                oldLogs.forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        log(ERROR, "Failed to delete old file: " + path, e);
                    }
                });
            } catch (IOException e) {
                log(ERROR, "Failed to list old files", e);
            }
            // create a new log file
            Path newFilePath = generateFilePath();
            currentFile = createNewFile(newFilePath);
            logFiles.add(newFilePath);
        } else {
            log(INFO, "Logging to file is disabled");
        }
    }

    private static long getCurrentSize() throws IOException {
        if (currentFile == null) return 0;
        return currentFile.size();
    }

    private static Path generateFilePath() {
        String newFileName = String.format(FILE_NAME_FORMAT, timestampFormat.format(new Date()));
        return logDirectory.resolve(newFileName);
    }

	private static FileChannel createNewFile(Path path) {
		try {
			FileChannel channel = FileChannel.open(path, CREATE, WRITE);
			if (channel.tryLock() == null) {
				log(WARNING, "Failed to lock log file :" + path);
				return null;
			}
			channel.truncate(0);
			String logHeader = "Logging started at " + Instant.now();
            writeFile(logHeader, channel);
            log(INFO, "Logging file: " + path);
			return channel;
		} catch (IOException e) {
			log(ERROR, "Failed to open log file: " + path);
			return null;
		}
	}

    private static void switchToNextFile() {
        synchronized (currentFile) {
            Path nextFilePath = generateFilePath();
            FileChannel nextFile = createNewFile(nextFilePath);
            logFiles.add(nextFilePath);
            if (logFiles.size() > MAX_FILE_COUNT) {
                Path oldestFile = logFiles.removeFirst();
                try {
                    Files.deleteIfExists(oldestFile);
                } catch (IOException e) {
                    log(ERROR, "Failed to delete the oldest file: " + oldestFile, e);
                }
            }
            try {
                currentFile.close();
            } catch (IOException e) {
                log(ERROR, "Failed to close last file: " + currentFile, e);
            }
            currentFile = nextFile;
        }
    }

    private static void writeFile(String line, FileChannel target) throws IOException {
        line = line + System.lineSeparator();
        int ignored = target.write(Charset.defaultCharset().encode(line));
    }

    private static void writeFile(String line) throws IOException {
        if (currentFile == null) return;
        synchronized (currentFile) {
            if (getCurrentSize() >= MAX_FILE_SIZE) {
                // Size up to limitation, switch to the next file
                out.println("[authlib-injector] [INFO] Size limit reached, switching file...");
                switchToNextFile();
            }
            writeFile(line, currentFile);
        }
    }

	/**
	 * 日志级别。
	 */
	public enum Level {
		/** 调试信息，默认仅在启用 verboseLogging 时输出。 */ DEBUG,
		/** 一般信息。 */ INFO,
		/** 警告信息。 */ WARNING,
		/** 错误信息。 */ ERROR;
	}

	/**
	 * 记录一条日志。
	 *
	 * @param level 日志级别
	 * @param message 内容
	 */
	public static void log(Level level, String message) {
		log(level, message, null);
	}

	/**
	 * 记录一条日志并附带异常堆栈。
	 *
	 * @param level 日志级别
	 * @param message 内容
	 * @param e 异常（可为 null）
	 */
	public static void log(Level level, String message, Throwable e) {
		if (level == Level.DEBUG && !Config.verboseLogging) {
			return;
		}
		String log = "[authlib-injector] [" + level + "] " + message;
		if (e != null) {
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			pw.println();
			e.printStackTrace(pw);
			pw.close();
			log += sw.toString();
		}
		// remove control characters to prevent messing up the console
		log = CONTROL_CHARACTERS_FILTER.matcher(log).replaceAll("");
		out.println(log);

		if (isFileEnabled) {
			try {
                writeFile(log);
			} catch (IOException ex) {
				out.println("[authlib-injector] [ERROR] Error writing to log file: " + ex);
			}
		}
	}
}
