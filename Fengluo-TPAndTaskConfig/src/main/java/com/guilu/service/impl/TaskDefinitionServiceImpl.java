package com.guilu.service.impl;

import cn.hutool.json.JSONArray;
import com.guilu.TaskLog.TaskExecutionLog;
import com.guilu.annotation.MFTask;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.po.TaskDefinition;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskType;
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
import org.quartz.JobDetail;
import org.quartz.ScheduleBuilder;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.*;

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
        return taskManager.getCancelTasks().keySet();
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
    private DispatchMFTask toDispatchMfTask(TaskDefinition taskDefinition){
        TaskType taskType = taskDefinition.getTaskType();
        if(taskType == null){
            throw new TaskException("任务类型禁止为空");
        }
        if(taskType == TaskType.BEAN){
            return beanDispatchMfTask(taskDefinition);
        }
        return null;
    }
    private DispatchMFTask beanDispatchMfTask(TaskDefinition taskDefinition){
        String handler = taskDefinition.getHandler();
        int i = handler.indexOf('#');
        String beanName = handler.substring(0,i+1);
        String method = handler.substring(i+1);
        String cronExpression = taskDefinition.getCronExpression();
        String taskName = taskDefinition.getTaskName();
        Object bean = applicationContext.getBean(beanName);
        if(ObjectUtils.isEmpty(bean)){
            throw new TaskException("无法获取执行Bean");
        }
        Method tarMethod = null;
        for (Method method1 : bean.getClass().getMethods()) {
            if(method1.getAnnotation(MFTask.class) != null){
                if(method1.getName().equals(method)){
                    tarMethod = method1;
                    break;
                }
            }
        }
        if(tarMethod == null){
            throw new TaskException("不存在该执行方法");
        }
        String paramsJson = taskDefinition.getParamsJson();
        Object[] args = JsonUtils.parseArray(paramsJson).toArray();
        return new DispatchMFTask(beanName, tarMethod, taskName, args, cronExpression, applicationContext);
    }
    private void runTask(DispatchMFTask mfTask){
        try {
            if(schedulerCondition(mfTask)){
                Scheduler scheduler = mfTask.getScheduler();
                if(scheduler != null){
                    scheduler.start();
                } else {
                    Scheduler schedulerByCron =
                            MfTaskUtils.getSchedulerByCron(mfTask.getCron(),
                                    MfTaskUtils.getJobDetail(mfTask,
                                            Map.of(DataKey.MFTASK,mfTask)
                                    ));
                    schedulerByCron.start();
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
