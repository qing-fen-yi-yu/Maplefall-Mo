package com.guilu.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONException;
import com.guilu.annotation.MFTask;
import com.guilu.domain.DispatchMFTask;
import com.guilu.domain.DispatchScheduledTask;
import com.guilu.domain.po.TaskDefinition;
import com.guilu.domain.vo.SpringScheduledTaskDfiVo;
import com.guilu.domain.vo.TaskExecutionVo;
import com.guilu.enums.TaskExecutionStatus;
import com.guilu.enums.TaskType;
import com.guilu.enums.TriggerType;
import com.guilu.exception.BusinessException.TaskException;
import com.guilu.mapper.TaskDefinitionMapper;
import com.guilu.serverClient.client.TaskClient;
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
    private final ApplicationContext applicationContext;
    private final TaskClient taskClient;

    @Override
    public void addTaskDefinition(TaskDefinition taskDefinition) {
        if(validTaskDefinitionData(taskDefinition)) {
            super.save(taskDefinition);
            DispatchMFTask dispatchMfTask = toDispatchMfTask(taskDefinition);
            boolean registry = taskClient.registerTask(dispatchMfTask,taskDefinition.getService(),taskDefinition.getInstanceConfig());
            if(!registry){
                throw new TaskException("任务注册失败");
            }
        }
    }

    @Override
    public TaskExecutionVo runTask(Long id, String instanceId,String service, Boolean test) {
        DispatchMFTask dispatchMfTask = toDispatchMfTask(getById(id));
        List<Object> res = taskClient.runTask(dispatchMfTask, service,instanceId, test);
        return TaskExecutionVo.builder()
                .runRes(res.get(0).toString())
                .taskExecutionStatus((TaskExecutionStatus) res.get(2))
                .build();
    }
    @Override
    public Set<String> getWaitTask(String service,String instanceId) {
        return taskClient.getWaitTask(service,instanceId);
    }

    @Override
    public List<SpringScheduledTaskDfiVo> getScheduledScanTask(String service,String instanceId) {
        Collection<DispatchScheduledTask> values = taskClient.getScheduleTasks().values();
        List<SpringScheduledTaskDfiVo> taskDfiVos = new ArrayList<>(values.size());
        for(DispatchScheduledTask task : values){
            SpringScheduledTaskDfiVo springScheduledTaskDfiVo = new SpringScheduledTaskDfiVo();
            springScheduledTaskDfiVo.setScheduledTaskName(task.getTaskId());
            springScheduledTaskDfiVo.setCancel(task.getCancel());
            taskDfiVos.add(springScheduledTaskDfiVo);
        }
        return taskDfiVos;
    }

    @Override
    public Boolean cancelTaskByName(String taskId, String service, String instanceConfig) {
        return taskClient.removeMFTaskByName(taskId,service,instanceConfig);
    }

    @Transactional
    @Override
    public boolean removeById(Serializable id) {
        TaskDefinition byId = getById(id);
        if(byId == null){
            throw new TaskException("该线程池并不存在");
        }
        super.removeById(id);
        String taskName = byId.getTaskName();
        String service = byId.getService();
        String instanceConfig = byId.getInstanceConfig();
        boolean b = taskClient.removeMFTaskByName(taskName,service,instanceConfig);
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
}
