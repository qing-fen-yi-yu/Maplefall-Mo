package com.guilu.TaskConfig.TaskLog;

import cn.hutool.core.io.FileUtil;
import com.guilu.domain.po.Task.TaskExecutionLogRecord;
import com.guilu.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;

/**
 * 业务模型结束时进行剩余未记录的任务执行记录保存
 */
@Slf4j
public class TaskExecutionLogLifecycle implements SmartLifecycle {

    private static final DateTimeFormatter FILE_TS =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final Path writePath;
    private final TaskExecutionLog taskExecutionLog;
    //设定启动状态,spring容器在关闭时只有为false的SmartLifecycle才执行stop方法
    private volatile boolean running;

    public TaskExecutionLogLifecycle(TaskExecutionLog taskExecutionLog, String path) {
        this.taskExecutionLog = taskExecutionLog;
        this.writePath = Paths.get(FileUtil.mainName(path));
    }

    @Override
    public void start() {
        this.running = true;
    }

    @Override
    public void stop() {
        this.running = false;
        Collection<TaskExecutionLogRecord> values = taskExecutionLog.getRecord().values();
        if (values.isEmpty()) return;

        if (!taskExecutionLog.publishRecord(new ArrayList<>(values))) {
            log.error("任务执行记录数据库持久化失败，回退写入文件: {}", writePath);
            try {
                String ts = LocalDateTime.now().format(FILE_TS);   // yyyyMMdd_HHmmss
                Path target = Paths.get(writePath + "_" + ts + ".json");
                File file = FileUtil.touch(target.toFile());
                FileUtil.appendString(
                        JsonUtils.parse(values).toJSONString(4),
                        file,
                        StandardCharsets.UTF_8);
                log.info("任务执行记录已回退写入文件: {}", target);
            } catch (Exception e) {
                log.error("日志记录文件写入失败", e);
            }
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}