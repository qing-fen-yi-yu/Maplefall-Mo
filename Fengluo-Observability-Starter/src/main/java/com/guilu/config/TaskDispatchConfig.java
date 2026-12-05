package com.guilu.config;

import cn.hutool.core.io.FileUtil;
import com.guilu.TaskConfig.TaskLog.ScheduledTaskLogPublisher;
import com.guilu.TaskConfig.TaskLog.TaskExecutionLog;
import com.guilu.TaskConfig.TaskService;
import com.guilu.instance.InstanceManager;
import com.guilu.manager.MfSchedulerManager;
import com.guilu.manager.Register.MfTaskRegister;
import com.guilu.manager.Register.ScheduledTaskRegister;
import com.guilu.manager.TaskManager;
import com.guilu.properties.TaskDispatchProperties;
import com.guilu.properties.TaskDispatchTypeCondition;
import com.guilu.serverClient.client.TaskClient;
import org.quartz.Scheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.quartz.QuartzAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;

import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;

@AutoConfiguration(after = QuartzAutoConfiguration.class)
@EnableConfigurationProperties(TaskDispatchProperties.class)
@ConditionalOnClass({TaskScheduler.class, Scheduler.class})
@ConditionalOnProperty(prefix = "task.dispatch", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class TaskDispatchConfig {
    @Bean
    public TaskManager taskManager(MfSchedulerManager mfSchedulerManager){
        return new TaskManager(mfSchedulerManager);
    }
    @Bean
    @Conditional(TaskDispatchTypeCondition.MFTask.class)
    public MfTaskRegister mfTaskRegister(ApplicationContext applicationContext, TaskManager taskManager,MfSchedulerManager mfSchedulerManager) {
        return new MfTaskRegister(taskManager,applicationContext,mfSchedulerManager);
    }
    @Bean
    @Conditional(TaskDispatchTypeCondition.SpringScheduled.class)
    public ScheduledTaskRegister scheduledTaskRegister(
            ScheduledAnnotationBeanPostProcessor annotationBeanPostProcessor,
            TaskManager taskManager,
            TaskDispatchProperties holder) {
        return new ScheduledTaskRegister(holder.getScheduledAno(), taskManager, annotationBeanPostProcessor);
    }
    @Bean(destroyMethod = "shutdownAll",initMethod = "startAll")
    public MfSchedulerManager mfSchedulerManager(TaskDispatchProperties taskDispatchProperties){
        return new MfSchedulerManager(new ConcurrentHashMap<>(taskDispatchProperties.getScheduler()));
    }
    @Bean
    public TaskService taskService(TaskManager taskManager, TaskExecutionLog taskExecutionLog,MfSchedulerManager mfSchedulerManager){
        return new TaskService(taskManager,taskExecutionLog,mfSchedulerManager);
    }
    @Bean
    public TaskExecutionLog taskExecutionLog(InstanceManager instanceManager, TaskClient taskClient,@Value("task.dispatch.unrecord.filepath") String filePath){
        return new TaskExecutionLog(instanceManager,taskClient, Paths.get(FileUtil.mainName(filePath)));
    }
    @Bean
    @ConditionalOnProperty(prefix = "task.dispatch",name = ".scheduled.taskrecord",havingValue = "true")
    public ScheduledTaskLogPublisher scheduledTaskLogPublisher(){
        return new ScheduledTaskLogPublisher();
    }
}
