package leaf.system.biz.timedtask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.annotate.DistributedLock;
import leaf.system.biz.datadict.service.SysDataDictService;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.util.Clazz;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.enums.CommonEnum;
import leaf.system.util.base.StringUtil;
import leaf.system.biz.timedtask.domain.dto.SysTimedTaskDTO;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskLogPO;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskPO;
import leaf.system.biz.timedtask.domain.vo.SysTimedTaskVO;
import leaf.system.biz.timedtask.enums.SysTimedTaskEnums;
import leaf.system.biz.timedtask.mapper.SysTimedTaskLogMapper;
import leaf.system.biz.timedtask.mapper.SysTimedTaskMapper;
import leaf.system.core.SysLog;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.util.SpringContextHolder;
import org.apache.commons.lang3.StringUtils;
import org.quartz.*;
import org.quartz.impl.matchers.GroupMatcher;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * 系统-定时任务模块 服务类
 *
 * @since 2026-11-21
 * @author LiuYF
 */
@Service
// 强制要求先初始化 springContextHolder
@DependsOn("springContextHolder")
public class SysTimedTaskService {
    @Autowired
    private Scheduler scheduler;

    @Autowired
    private SysTimedTaskMapper mapper;
    @Autowired
    private SysTimedTaskLogMapper timedTaskLogMapper;
    @Autowired
    private SysDataDictService dictService;

    /**
     * 项目启动时，初始化定时器
     * 主要是防止手动修改数据库导致未同步到定时任务处理（注：不能手动修改数据库ID和任务组名，否则会导致脏数据）
     */
    public void init() throws SchedulerException {
        scheduler.clear();
        scheduler.start();

        // 1. 查询所有已暂停的定时任务列表
        List<SysTimedTaskPO> timedTaskList = mapper.selectList(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .select(
                                SysTimedTaskPO::getId,
                                SysTimedTaskPO::getName,
                                SysTimedTaskPO::getTaskGroup,
                                SysTimedTaskPO::getMethodPath,
                                SysTimedTaskPO::getCronExpression,
                                SysTimedTaskPO::getStatus,
                                SysTimedTaskPO::getMisfirePolicy,
                                SysTimedTaskPO::getConcurrentExecute
                        )
                        .in(
                                SysTimedTaskPO::getStatus,
                                SysTimedTaskEnums.Status.START.getCode(),
                                SysTimedTaskEnums.Status.PAUSE.getCode()
                        )
        );

        for (SysTimedTaskPO timedTask : timedTaskList) {
            addTimedTask(
                    timedTask.getId(), timedTask.getTaskGroup(), timedTask.getCronExpression(), timedTask.getMethodPath(),
                    timedTask.getStatus(), timedTask.getMisfirePolicy(), timedTask.getConcurrentExecute(), timedTask.getIsLog()
            );
        }

        SysLog.app("【系统-定时任务-初始化】 初始化定时任务");
    }

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysTimedTaskPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .select(
                                SysTimedTaskPO::getId,
                                SysTimedTaskPO::getName,
                                SysTimedTaskPO::getTaskGroup,
                                SysTimedTaskPO::getMethodPath,
                                SysTimedTaskPO::getCronExpression,
                                SysTimedTaskPO::getStatus,
                                SysTimedTaskPO::getMisfirePolicy,
                                SysTimedTaskPO::getConcurrentExecute,
                                SysTimedTaskPO::getIsLog,
                                SysTimedTaskPO::getMemo
                        )
                        .eq(SysTimedTaskPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysTimedTaskVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysTimedTaskDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysTimedTaskPO> queryWrapper = new LambdaQueryWrapper<SysTimedTaskPO>()
                .select(
                        SysTimedTaskPO::getId,
                        SysTimedTaskPO::getName,
                        SysTimedTaskPO::getTaskGroup,
                        SysTimedTaskPO::getMethodPath,
                        SysTimedTaskPO::getCronExpression,
                        SysTimedTaskPO::getStatus,
                        SysTimedTaskPO::getMisfirePolicy,
                        SysTimedTaskPO::getConcurrentExecute,
                        SysTimedTaskPO::getIsLog,
                        SysTimedTaskPO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getName()), SysTimedTaskPO::getName, dto.getName())
                .like(StringUtils.isNotEmpty(dto.getTaskGroup()), SysTimedTaskPO::getTaskGroup, dto.getTaskGroup())
                .like(StringUtils.isNotEmpty(dto.getMethodPath()), SysTimedTaskPO::getMethodPath, dto.getMethodPath())
                .like(StringUtils.isNotEmpty(dto.getCronExpression()), SysTimedTaskPO::getCronExpression, dto.getCronExpression())
                .like(dto.getStatus() != null, SysTimedTaskPO::getStatus, dto.getStatus())
                .like(dto.getMisfirePolicy() != null, SysTimedTaskPO::getMisfirePolicy, dto.getMisfirePolicy())
                .like(dto.getConcurrentExecute() != null, SysTimedTaskPO::getConcurrentExecute, dto.getConcurrentExecute())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysTimedTaskPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysTimedTaskPO> mainList = mainPage.getRecords();

        // 查询分组数据字典
        Map<String, String> groupMap = dictService.getDictByCode("SYS_TIMEDTASK_GROUP")
                .stream().collect(
                        HashMap::new,
                        (map, item) ->
                                map.putIfAbsent(item.getValue(), item.getName()),
                        HashMap::putAll
                );
        List<SysTimedTaskVO> result = mainList.stream()
                .map(item -> {
                    SysTimedTaskVO vo = new SysTimedTaskVO(item);
                    vo.setTaskGroupDesc(groupMap.get(item.getTaskGroup()));
                    return vo;
                })
                .toList();

        return ApiResponse.success(result).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysTimedTaskDTO dto) {
        // 校验请求参数
        ApiResponse valid = this.validReqParams(dto);
        if(!valid.isSuccess()) {
            return valid;
        }

        SysTimedTaskPO po = new SysTimedTaskPO();
        po.setName(dto.getName());
        po.setTaskGroup(dto.getTaskGroup());
        po.setMethodPath(dto.getMethodPath());
        po.setCronExpression(dto.getCronExpression());
        po.setStatus(dto.getStatus());
        po.setMisfirePolicy(dto.getMisfirePolicy());
        po.setConcurrentExecute(dto.getConcurrentExecute());
        po.setIsLog(dto.getIsLog());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);

        if (n == 0) {
            return ApiResponse.error("操作失败");
        }

        // 添加定时任务
        boolean result = this.addTimedTask(
                po.getId(), po.getTaskGroup(), po.getCronExpression(), po.getMethodPath(),
                po.getStatus(), po.getMisfirePolicy(), po.getConcurrentExecute(), po.getIsLog()
        );
        return result ? ApiResponse.success(new SysTimedTaskVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @DistributedLock(
            name = "ls-timedTask-updateOrDelete",
            key = "#dto.id",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public ApiResponse update(SysTimedTaskDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        ApiResponse valid = this.validReqParams(dto);
        if(!valid.isSuccess()) {
            return valid;
        }

        // TODO 校验方法路径是否合法
        
        // 查询
        SysTimedTaskPO timedTask = mapper.selectOne(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .eq(SysTimedTaskPO::getId, dto.getId())
        );

        if (timedTask == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysTimedTaskPO>()
                        .set(SysTimedTaskPO::getName, dto.getName())
                        .set(SysTimedTaskPO::getTaskGroup, dto.getTaskGroup())
                        .set(SysTimedTaskPO::getMethodPath, dto.getMethodPath())
                        .set(SysTimedTaskPO::getCronExpression, dto.getCronExpression())
                        .set(SysTimedTaskPO::getStatus, dto.getStatus())
                        .set(SysTimedTaskPO::getMisfirePolicy, dto.getMisfirePolicy())
                        .set(SysTimedTaskPO::getConcurrentExecute, dto.getConcurrentExecute())
                        .set(SysTimedTaskPO::getIsLog, dto.getIsLog())
                        .set(SysTimedTaskPO::getMemo, dto.getMemo())
                        .setSql("ls_update_time = now()")
                        .set(SysTimedTaskPO::getLsUpdateBy, backendLoginId)
                        .eq(SysTimedTaskPO::getId, dto.getId())
                        .eq(SysTimedTaskPO::getTaskGroup, timedTask.getTaskGroup())
        );

        if (n == 0) {
            return ApiResponse.error("操作失败");
        }

        // 删除定时任务
        this.deleteTimedTask(dto.getId(), timedTask.getTaskGroup());
        // 添加定时任务
        boolean result = this.addTimedTask(
                dto.getId(), dto.getTaskGroup(), dto.getCronExpression(), dto.getMethodPath(),
                dto.getStatus(), dto.getMisfirePolicy(), dto.getConcurrentExecute(), dto.getIsLog()
        );
        return result ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @DistributedLock(
            name = "ls-timedTask-updateOrDelete",
            key = "#id",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public ApiResponse delete(String id) {
        // 查询
        SysTimedTaskPO timedTask = mapper.selectOne(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .eq(SysTimedTaskPO::getId, id)
        );

        if (timedTask == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .eq(SysTimedTaskPO::getId, id)
                        .eq(SysTimedTaskPO::getTaskGroup, timedTask.getTaskGroup())
        );

        if (n == 0) {
            return ApiResponse.error("操作失败");
        }

        // 删除定时任务
        this.deleteTimedTask(id, timedTask.getTaskGroup());
        return ApiResponse.success();
    }

    /**
     * 执行
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse execute(String id) {
        // 查询
        SysTimedTaskPO current = mapper.selectOne(
                new LambdaQueryWrapper<SysTimedTaskPO>()
                        .select(SysTimedTaskPO::getMethodPath, SysTimedTaskPO::getIsLog)
                        .eq(SysTimedTaskPO::getId, id)
                        .last("limit 1")
        );
        // 执行
        boolean result = executeTimedTask(id, current.getMethodPath(), current.getIsLog(), false);

        if (result) {
            return ApiResponse.success();
        }
        return ApiResponse.error("执行失败");
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysTimedTaskPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysTimedTaskPO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysTimedTaskPO::getId;
            case "name" -> SysTimedTaskPO::getName;
            case "taskGroup" -> SysTimedTaskPO::getTaskGroup;
            case "methodPath" -> SysTimedTaskPO::getMethodPath;
            case "cronExpression" -> SysTimedTaskPO::getCronExpression;
            // 默认排序字段
            default -> SysTimedTaskPO::getId;
        };
    }

    /**
     * 校验请求参数
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse
     */
    private ApiResponse validReqParams(SysTimedTaskDTO dto) {
        if(StringUtils.isEmpty(dto.getMethodPath())) {
            return ApiResponse.error("任务描述不能为空");
        }
        if(StringUtils.isEmpty(dto.getName())) {
            return ApiResponse.error("任务名称不能为空");
        }
        if(StringUtils.isEmpty(dto.getTaskGroup())) {
            return ApiResponse.error("任务分组不能为空");
        }
        if(StringUtils.isEmpty(dto.getMethodPath())) {
            return ApiResponse.error("函数路径不能为空");
        }
        if(StringUtils.isEmpty(dto.getCronExpression())) {
            return ApiResponse.error("Cron表达式不能为空");
        }
        if(dto.getStatus() == null) {
            return ApiResponse.error("状态不能为空");
        }
        if(dto.getMisfirePolicy() == null) {
            return ApiResponse.error("故障策略不能为空");
        }
        if(dto.getConcurrentExecute() == null) {
            return ApiResponse.error("并发执行不能为空");
        }
        if(dto.getIsLog() == null) {
            return ApiResponse.error("是否记录日志不能为空");
        }
        return ApiResponse.success();
    }

    /**
     * 添加定时任务
     *
     * @param id 定时任务ID
     * @param taskGroup 任务分组
     * @param cron cron表达式
     * @param methodPath 方法路径
     * @param status 状态
     * @param misfirePolicy 执行策略
     * @param concurrentExecute 并发执行
     * @param isLog 是否记录日志
     * @return true添加成功
     */
    public boolean addTimedTask(
            String id,
            String taskGroup,
            String cron,
            String methodPath,
            String status,
            String misfirePolicy,
            String concurrentExecute,
            String isLog
    ) {
        if (SysTimedTaskEnums.Status.STOP.eq(status)) {
            return true;
        }

        try {
            // 任务名
            JobKey jobKey = JobKey.jobKey(id, taskGroup);

            // 是否允许并发执行
            Class<? extends Job> jobClass = CommonEnum.YesNo.YES.eq(concurrentExecute) ?
                    TimedTaskJob.class : TimedTaskJobDisallowConcurrent.class;

            JobDetail jobDetail = JobBuilder.newJob(jobClass)
                    .withIdentity(jobKey)
                    // 放入参数，运行时的方法可以获取
                    .usingJobData("timedTaskId", id)
                    .usingJobData("methodPath", methodPath)
                    .usingJobData("isLog", isLog)
                    .build();

            // 表达式调度构建器
            CronScheduleBuilder cb = CronScheduleBuilder.cronSchedule(cron);

            // 设置执行策略
            switch (SysTimedTaskEnums.MisfirePolicy.getByCode(misfirePolicy)) {
                // 默认
                case DEFAULT:
                    break;
                // 行为：调度器会立即执行所有错过的触发，然后恢复正常调度
                // 适用场景：需要确保每个触发都执行，不计较时间延迟
                case IMMEDIATE:
                    cb = cb.withMisfireHandlingInstructionIgnoreMisfires();
                    break;
                // 行为：立即执行一次（针对最近一次错过），然后恢复正常调度
                // 适用场景：平衡实时性和系统负载，只补偿最近一次的错过
                case NEXT_ONE:
                    cb = cb.withMisfireHandlingInstructionFireAndProceed();
                    break;
                // 行为：错过触发就被忽略，只等待下一次正常的触发时间
                // 适用场景：对实时性要求不高，可以接受错过执行的任务
                case IGNORE:
                    cb = cb.withMisfireHandlingInstructionDoNothing();
                    break;
            }

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(id, taskGroup)
                    .withSchedule(cb)
                    .build();

            // 判断是否存在
            if (scheduler.checkExists(jobKey)) {
                // 防止创建时存在数据问题 先移除，然后在执行创建操作
                scheduler.deleteJob(jobKey);
            }

            // 调度任务
            scheduler.scheduleJob(jobDetail, trigger);

            // 是否是暂停状态
            if (SysTimedTaskEnums.Status.PAUSE.eq(status)) {
                scheduler.pauseJob(jobKey);
            }
            return true;
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-添加定时任务】\n", SysLog.getException(e));
            return false;
        }
    }

    /**
     * 删除定时任务
     *
     * @param id 定时任务ID
     * @return true删除成功
     */
    public boolean deleteTimedTask(String id, String taskGroup) {
        try {
            return scheduler.deleteJob(JobKey.jobKey(id, taskGroup));
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-删除定时任务】\n", SysLog.getException(e));
           return false;
        }
    }

    /**
     * 恢复任务
     *
     * @param id 定时任务ID
     * @param taskGroup 任务分组
     * @return true恢复成功
     */
    public boolean resumeJob(String id, String taskGroup) {
        try {
            scheduler.resumeJob(JobKey.jobKey(id, taskGroup));
            return true;
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-恢复任务】\n", SysLog.getException(e));
            return false;
        }
    }

    /**
     * 暂停任务
     *
     * @param id 定时任务ID
     * @param taskGroup 任务分组
     * @return true暂停成功
     */
    public boolean pauseJob(String id, String taskGroup) {
        try {
            scheduler.pauseJob(JobKey.jobKey(id, taskGroup));
            return true;
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-暂停任务】\n", SysLog.getException(e));
            return false;
        }
    }

    /**
     * 获取定时任务分组
     *
     * @return 定时任务分组
     */
    public List<String> getTimedTaskGroup() {
        try {
            return scheduler.getJobGroupNames();
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-获取定时任务分组】\n", SysLog.getException(e));
            return null;
        }
    }

    /**
     * 获取定时任务
     *
     * @return List<SysTimedTaskVO>
     */
    public List<SysTimedTaskVO> getTimedTask() {
        return getTimedTask(null);
    }

    /**
     * 获取指定任务分组下的定时任务（任务分组为 null 时获取所有任务分组的定时任务）
     *
     * @param taskGroup 任务分组
     * @return List<SysTimedTaskVO>
     * [{
     *      "name":"e3be9750d0774c158cf187c7850cc523",
     *      "group":"TaskTestTemp",
     *      "cron":"0/5 * * * * ?",
     *      "methodPath":"lyf.common.test.PdmTest.t('123')"
     * }]
     */
    public List<SysTimedTaskVO> getTimedTask(String taskGroup) {
        try {
            List<SysTimedTaskVO> result = new ArrayList<>();

            // 遍历分组
            for (String group : scheduler.getJobGroupNames()) {
                if (taskGroup != null && !taskGroup.equals(group)) {
                    continue;
                }

                // 遍历该分组下的所有定时任务
                for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(group))) {
                    String name = jobKey.getName();
                    Trigger trigger = scheduler.getTrigger(new TriggerKey(name, group));

                    // 查看参数
                    JobDataMap dataMap = scheduler.getJobDetail(JobKey.jobKey(name, group)).getJobDataMap();

                    SysTimedTaskVO timedTask = new SysTimedTaskVO();
                    timedTask.setName(name);
                    timedTask.setTaskGroup(group);

                    if (trigger instanceof CronTrigger) {
                        timedTask.setConcurrentExecute(((CronTrigger) trigger).getCronExpression());
                    } else {
                        timedTask.setConcurrentExecute("该触发器不是CronTrigger类型");
                    }

                    timedTask.setMethodPath(String.valueOf(dataMap.get("methodPath")));

                    result.add(timedTask);
                }
            }
            return result;
        } catch (SchedulerException e) {
            SysLog.error("【系统-定时任务-获取指定任务分组下的定时任务】\n", SysLog.getException(e));
            return null;
        }
    }

    /**
     * 获取最近几次运行时间
     *
     * @param cron cron表达式
     * @param num 次数
     * @return 最近几次运行时间，JSONList 类型
     */
    public static List<LocalDateTime> getNextExecTime(String cron, int num) {
        List<LocalDateTime> result = new ArrayList<>();
        CronTriggerImpl cronTriggerImpl = new CronTriggerImpl();

        try {
            cronTriggerImpl.setCronExpression(cron);//这个是重点，一行代码搞定
        } catch (ParseException e) {
            e.printStackTrace();
        }

        List<Date> dates = TriggerUtils.computeFireTimes(cronTriggerImpl, null, num);
        for (Date date : dates) {
            result.add(
                    date.toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
            );
        }
        return result;
    }

    /**
     * 执行定时任务
     *
     * @param id 定时任务ID
     * @param methodPath 函数路径
     * @param isLog 是否记录日志
     * @param isAuto 是否自动触发
     * @return true执行成功
     */
    public boolean executeTimedTask(String id, String methodPath, String isLog, boolean isAuto) {
        // 开始时间
        LocalDateTime start = LocalDateTime.now();
        String[] split = methodPath.split("\\(");

        // 结果
        String result = "";
        String status = CommonEnum.YesNo.NO.getCode();

        Object[] methodParams = this.getMethodParams(methodPath);

        try {
            Object successResult;

            if (methodParams == null) {
                successResult = Clazz.invokeSpring(split.length > 0 ? split[0] : methodPath);
            } else {
                successResult = Clazz.invokeSpring(split.length > 0 ? split[0] : methodPath, methodParams);
            }
            status = CommonEnum.YesNo.YES.getCode();

            if (successResult != null) {
                result = String.valueOf(successResult);
            }
        } catch (Exception e) {
            result = e.getMessage();
            SysLog.error("【系统-定时任务-执行定时任务】\n", SysLog.getException(e));
        }

        // 结束时间
        LocalDateTime end = LocalDateTime.now();
        // 相差毫秒数
        long time = Duration.between(start, end).toMillis();

        if (CommonEnum.YesNo.YES.eq(isLog)) {
            SysTimedTaskLogPO po = new SysTimedTaskLogPO();
            po.setTimedTaskId(id);
            po.setMethodPath(methodPath);
            po.setStartTime(start);
            po.setEndTime(end);
            po.setTime(time);
            po.setStatus(status);
            po.setType(isAuto ? "1" : "2");
            po.setResult(result);
            timedTaskLogMapper.insert(po);
        }
        return "1".equals(status);
    }

    /**
     * 定时任务处理（允许并发执行）
     */
    public static class TimedTaskJob implements Job {
        /**
         * 执行任务
         *
         * @param context JobExecutionContext 对象
         */
        public void execute(JobExecutionContext context) {
            SysTimedTaskService timedTaskService = SpringContextHolder.getBean(SysTimedTaskService.class);
            JobDataMap dataMap = context.getJobDetail().getJobDataMap();
            timedTaskService.executeTimedTask(dataMap.getString("timedTaskId"), dataMap.getString("methodPath"), dataMap.getString("isLog"), true);
        }
    }

    /**
     * 定时任务处理（禁止并发执行）
     */
    @DisallowConcurrentExecution
    public static class TimedTaskJobDisallowConcurrent implements Job {
        /**
         * 执行任务
         *
         * @param context JobExecutionContext 对象
         */
        public void execute(JobExecutionContext context) {
            SysTimedTaskService timedTaskService = SpringContextHolder.getBean(SysTimedTaskService.class);
            JobDataMap dataMap = context.getJobDetail().getJobDataMap();
            timedTaskService.executeTimedTask(dataMap.getString("timedTaskId"), dataMap.getString("methodPath"), dataMap.getString("isLog"), true);
        }
    }

    /**
     * 获取method方法参数相关列表
     *
     * @param invokeTarget 目标字符串
     * @return method方法相关参数列表
     */
    private Object[] getMethodParams(String invokeTarget) {
        String methodStr = StringUtil.substring(invokeTarget, "(", ")");

        if (StringUtils.isEmpty(methodStr)) {
            return null;
        }

        String[] params = methodStr.split(",(?=([^\"']*[\"'][^\"']*[\"'])*[^\"']*$)");
        Object[] result = new Object[params.length];

        for (int i = 0; i < params.length; i++) {
            try {
                String param = params[i] == null ? "" : params[i].trim();

                if ("null".equalsIgnoreCase(param)) {
                    result[i] = null;
                } else if (param.startsWith("'") || param.startsWith("\""))
                // String字符串类型，以'或"开头
                {
                    result[i] = param.substring(1, param.length() - 1);
                } else if ("true".equalsIgnoreCase(param) || "false".equalsIgnoreCase(param))
                // boolean布尔类型，等于true或者false
                {
                    result[i] = Boolean.valueOf(param);
                } else if (param.endsWith("L") || param.endsWith("l"))
                // long长整形，以L结尾
                {
                    result[i] = Long.valueOf(param.substring(0, param.length() - 1));
                } else if (param.endsWith("D") || param.endsWith("d"))
                // double浮点类型，以D结尾
                {
                    result[i] = Double.valueOf(param.substring(0, param.length() - 1));
                } else if (param.endsWith("F") || param.endsWith("f"))
                // float浮点类型，以D结尾
                {
                    result[i] = Float.valueOf(param.substring(0, param.length() - 1));
                }
                // LocalDateTime：yyyy-MM-dd HH:mm:ss
                else if (param.matches("\\d{4}-\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2}")) {
                    result[i] = LocalDateTime.parse(param.replace(" ", "T"));
                }
                // LocalDate：yyyy-MM-dd
                else if (param.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    result[i] = LocalDate.parse(param);
                }
                else
                // 其他类型
                {
                    // 整形
                    result[i] = Integer.parseInt(param);
                }
            } catch (Exception e) {
                result[i] = null;
            }
        }
        return result;
    }
}
