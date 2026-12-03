package com.guilu.config;

import com.guilu.TaskConfig.TaskLog.ScheduledTaskLogPublisher;
import com.guilu.TaskConfig.TaskLog.TaskExecutionLog;
import com.guilu.TaskConfig.TaskLog.TaskExecutionLogLifecycle;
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

import java.util.concurrent.ConcurrentHashMap;

//todo 任务配置参数优化
@AutoConfiguration(after = QuartzAutoConfiguration.class)
@EnableConfigurationProperties(TaskDispatchProperties.class)
@ConditionalOnClass({TaskScheduler.class, Scheduler.class})
@ConditionalOnProperty(prefix = "task.dispatch", name = "enabled",
        havingValue = "true", matchIfMissing = true)
public class TaskDispatchConfig {
    @Bean
    public TaskManager taskManager(){
        return new TaskManager();
    }
    @Bean
    @Conditional(TaskDispatchTypeCondition.MFTask.class)
    public MfTaskRegister mfTaskRegister(ApplicationContext applicationContext, TaskManager taskManager) {
        return new MfTaskRegister(taskManager,applicationContext);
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
    public TaskService taskService(TaskManager taskManager, TaskExecutionLog taskExecutionLog){
        return new TaskService(taskManager,taskExecutionLog);
    }
    @Bean
    public TaskExecutionLog taskExecutionLog(InstanceManager instanceManager, TaskClient taskClient){
        return new TaskExecutionLog(instanceManager,taskClient);
    }
    @Bean
    public ScheduledTaskLogPublisher scheduledTaskLogPublisher(){
        return new ScheduledTaskLogPublisher();
    }
    @Bean
    public TaskExecutionLogLifecycle taskExecutionLogLifecycle(TaskExecutionLog taskExecutionLog,
                                                               @Value("task.dispatch.unrecord.filepath") String filePath){
        return new TaskExecutionLogLifecycle(taskExecutionLog,filePath);
    }
}
