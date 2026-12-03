package com.guilu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guilu.domain.dto.query.TaskExecutionQueryDto;
import com.guilu.domain.po.Task.TaskExecutionRecord;
import com.guilu.domain.po.TaskExecution;
import com.guilu.domain.query.QueryPage;
import com.guilu.domain.po.Task.TaskExecutionLogRecord;
import com.guilu.mapper.TaskExecutionMapper;
import com.guilu.service.ITaskExecutionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.guilu.utils.BeanUtils;
import com.guilu.utils.queryUtil.QueryCreateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 任务执行记录 服务实现类
 * </p>
 *
 * @author 归鹭
 * @since 2026-10-12
 */
@Service
@RequiredArgsConstructor
public class TaskExecutionServiceImpl extends ServiceImpl<TaskExecutionMapper, TaskExecution> implements ITaskExecutionService {
    private final QueryCreateUtils<TaskExecution> queryCreateUtils = new QueryCreateUtils<>();

    @Override
    public List<TaskExecution> getRecentTaskExecRecord(Map<String, TaskExecutionLogRecord> recordMap) {
        List<TaskExecutionRecord> list = recordMap.values()
                .stream().map(TaskExecutionLogRecord::getTaskExecution)
                .toList();
        return BeanUtils.copyList(list,TaskExecution.class);
    }

    @Override
    public Page<TaskExecution> pageQueryExecution(TaskExecutionQueryDto queryDto) {
        QueryWrapper<TaskExecution> taskExecutionQueryWrapper = queryCreateUtils.generateQueryWrapper(queryDto);
        QueryPage page = queryDto.getPage();
        return page(new Page<>(page.getCurrent(),page.getPageSize()),taskExecutionQueryWrapper);
    }
}
