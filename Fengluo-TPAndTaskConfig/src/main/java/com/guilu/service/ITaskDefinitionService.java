package com.guilu.service;

import com.guilu.domain.po.TaskDefinition;
import com.baomidou.mybatisplus.extension.service.IService;
import com.guilu.domain.vo.SpringScheduledTaskDfiVo;
import com.guilu.domain.vo.TaskExecutionVo;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 任务定义 服务类
 * </p>
 *
 * @author 归鹭
 * @since 2026-10-12
 */
public interface ITaskDefinitionService extends IService<TaskDefinition> {

    void addTaskDefinition(TaskDefinition taskDefinition);

    List<TaskExecutionVo> runTask(Long id, String instanceId,String service, Boolean test);

    Set<String> getWaitTask(String service,String instanceId);

    List<SpringScheduledTaskDfiVo> getScheduledScanTask(String service,String instanceId);

    Boolean cancelTaskByName(String taskId, String service, String instanceConfig);
}
