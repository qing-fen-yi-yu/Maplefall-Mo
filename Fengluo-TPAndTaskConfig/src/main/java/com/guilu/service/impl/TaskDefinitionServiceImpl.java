package com.guilu.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONException;
import com.guilu.TaskLog.TaskExecutionLog;
import com.guilu.annotation.MFTask;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.Task;
import com.guilu.domain.po.TaskDefinition;
import com.guilu.domain.vo.SpringScheduledTaskDfiVo;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskStatus;
import com.guilu.enums.TaskType;
import com.guilu.enums.TriggerType;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.manager.TaskManager;
import com.guilu.mapper.TaskDefinitionMapper;
import com.guilu.quartz.MfTaskUtils;
import com.guilu.quartz.constants.DataKey;
import com.guilu.service.ITaskDefinitionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guilu.service.ITaskGroupRelationService;
import com.guilu.service.ITaskGroupService;
import com.guilu.utils.JsonUtils;
import com.guilu.utils.ObjectUtils;
import com.guilu.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.quartz.*;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 任务定义 服务实现类
 * </p>
 *
 * @author 归鹭
 * @since 2026-10-12
 */
@Service
@RequiredArgsConstructor
public class TaskDefinitionServiceImpl extends ServiceImpl<TaskDefinitionMapper, TaskDefinition> implements ITaskDefinitionService {
    private final ITaskGroupRelationService relationService;
    private final ITaskGroupService taskGroupService;
    private final TaskManager taskManager;
    private final ApplicationContext applicationContext;
    private final TaskExecutionLog taskExecutionLog;

    @Override
    public void addTaskDefinition(TaskDefinition taskDefinition) {
        if(validTaskDefinitionData(taskDefinition)) {
            super.save(taskDefinition);
            DispatchMFTask dispatchMfTask = toDispatchMfTask(taskDefinition);
            boolean registry = taskManager.toRegistry(dispatchMfTask);
            if(!registry){
                throw new TaskException("任务注册失败");
            }
        }
    }

    @Override
    public TaskExecutionVo runTask(String id, String instanceId, Boolean test) {
        long now = System.currentTimeMillis();
        //返回任务的执行信息
        DispatchMFTask mfTask = taskManager.getMFTaskByName(id);
        if(mfTask == null) {
            throw new TaskException("不存在该任务");
        }
        if(!test){
            runTask(mfTask);
        } else {
            //测试任务-只运行一次
            testTask(mfTask);
        }
        return taskExecutionLog.getTaskExecution(id,now);
    }
    @Override
    public Set<String> getWaitTask() {
        return taskManager.getWaitTask().stream().map(Task::getTaskId).collect(Collectors.toSet());
    }

    @Override
    public List<SpringScheduledTaskDfiVo> getScheduledScanTask() {
        Collection<DispatchScheduledTask> values = taskManager.getScheduleTasks().values();
        List<SpringScheduledTaskDfiVo> taskDfiVos = new ArrayList<>(values.size());
        for(DispatchScheduledTask task : values){
            SpringScheduledTaskDfiVo springScheduledTaskDfiVo = new SpringScheduledTaskDfiVo();
            springScheduledTaskDfiVo.setScheduledTaskName(task.getTaskId());
            springScheduledTaskDfiVo.setCancel(task.getCancel());
            taskDfiVos.add(springScheduledTaskDfiVo);
        }
        return taskDfiVos;
    }

    @Transactional
    @Override
    public boolean removeById(Serializable id) {
        super.removeById(id);
        boolean b = taskManager.removeMFTaskByName(id.toString());
        if(!b){
            throw new TaskException("任务取消失败");
        }
        return true;
    }

    private boolean validTaskDefinitionData(TaskDefinition taskDefinition){
        TaskType taskType = taskDefinition.getTaskType();
        String cronExpression = taskDefinition.getCronExpression();
        return ObjectUtils.isNotEmpty(taskType) && StringUtils.isNotBlank(cronExpression);
    }
    private DispatchMFTask toDispatchMfTask(TaskDefinition def) {
        TaskType taskType = def.getTaskType();
        if (taskType == null) {
            throw new TaskException("任务类型禁止为空");
        }
        return switch (taskType) {
            case BEAN -> beanDispatchMfTask(def);
        };
    }

    private DispatchMFTask beanDispatchMfTask(TaskDefinition def) {
        String handler = def.getHandler();
        int sep = handler == null ? -1 : handler.indexOf('#');
        if (sep <= 0 || sep == handler.length() - 1) {
            throw new TaskException("The handler format must be BeanName'#'Method");
        }
        String beanName = handler.substring(0, sep).trim();
        String methodName = handler.substring(sep + 1).trim();

        String cron = def.getCronExpression();
        if (!CronExpression.isValidExpression(cron)) {
            throw new TaskException("Cron 表达式不合法: " + cron);
        }

        Object bean;
        try {
            bean = applicationContext.getBean(beanName);
        } catch (NoSuchBeanDefinitionException e) {
            throw new TaskException("无法获取执行Bean: " + beanName, e);
        }

        // 代理对象上拿不到方法注解，回到目标类上查找
        Method target = null;
        for (Method m : AopUtils.getTargetClass(bean).getMethods()) {
            if (m.getName().equals(methodName) && m.isAnnotationPresent(MFTask.class)) {
                if (target != null) {
                    throw new TaskException("存在多个同名的 @MFTask 方法: " + methodName);
                }
                target = m;
            }
        }
        if (target == null) {
            throw new TaskException("不存在该执行方法: " + handler);
        }

        // 用库里的主键做 taskId，runTask / removeById 才能用同一个 key 找到它
        DispatchMFTask task = new DispatchMFTask(
                beanName, target, String.valueOf(def.getId()),
                parseArgs(def.getParamsJson(), target), cron, applicationContext);
        task.setTriggerType(TriggerType.CRON);
        return task;
    }

    private Object[] parseArgs(String paramsJson, Method method) {
        Class<?>[] types = method.getParameterTypes();
        JSONArray array;
        try {
            array = StringUtils.isBlank(paramsJson) ? new JSONArray() : JsonUtils.parseArray(paramsJson);
        } catch (JSONException e) {
            throw new TaskException("任务参数不是合法的 JSON 数组", e);
        }
        if (array.size() != types.length) {
            throw new TaskException("任务参数个数不匹配: 方法需要 " + types.length + " 个, 实际 " + array.size() + " 个");
        }
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = Convert.convert(types[i], array.get(i));
        }
        return args;
    }
    private void runTask(DispatchMFTask mfTask){
        try {
            if(schedulerCondition(mfTask)){
                Scheduler scheduler = mfTask.getScheduler();
                if(scheduler != null){
                    scheduler.start();
                } else {
                    Scheduler s = MfTaskUtils.getSchedulerByCron(mfTask.getCron(),
                            MfTaskUtils.getJobDetail(mfTask, Map.of(DataKey.MFTASK, mfTask)));
                    mfTask.setQuartzSchedule(s, new JobKey(mfTask.getTaskId(), mfTask.getGroup()));
                    mfTask.setTaskStatus(TaskStatus.Started);
                    s.start();
                }
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }
    private void testTask(DispatchMFTask mfTask){
        if(schedulerCondition(mfTask)){
            JobDetail jobDetail = MfTaskUtils.getJobDetail(mfTask, Map.of(DataKey.MFTASK, mfTask));
            try {
                Scheduler scheduler = MfTaskUtils.getSchedulerByTime(new String[]{"1"},jobDetail);
                scheduler.start();
            } catch (SchedulerException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private boolean schedulerCondition(DispatchMFTask mfTask) {
        //判断能否进行使用调度器
        try {
            Scheduler scheduler = mfTask.getScheduler();
            if (scheduler == null) {
                return true;
            } else {
                return !scheduler.isStarted();
            }
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }
    }
}
