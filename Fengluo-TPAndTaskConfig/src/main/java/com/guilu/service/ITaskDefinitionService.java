package com.guilu.service;

import com.guilu.domain.po.TaskDefinition;
import com.baomidou.mybatisplus.extension.service.IService;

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

    String runTask(String id,String instanceId,Boolean test);
}
