package leaf.system.biz.timedtask.method;

import leaf.system.biz.log.service.SysLogService;
import leaf.system.biz.timedtask.service.SysTimedTaskService;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 系统-定时任务模块 方法
 *
 * @author LiuYF
 * @since 2026-11-22
 */
@Component
public class SysTimedTaskMethod {
    @Autowired
    private SysTimedTaskService service;
    @Autowired
    private SysLogService logService;

    /**
     * 清理指定天数之前的日志
     *
     * @param day 多少天之前
     * @return 清理信息
     */
    public String clearLogBeforeDay(int day) {
        return logService.clearLogBeforeDay(day);
    }

    /**
     * 定时任务demo
     *
     * @param desc 描述
     * @param timedTaskId 查询定时任务id
     * @param isLog 是否打印日志
     * @param l long
     * @param f float
     * @param d double
     * @param t LocalDateTime
     * @param date LocalDate
     * @return ApiResponse
     */
    public ApiResponse demo(
            String desc,
            int timedTaskId,
            boolean isLog,
            long l,
            float f,
            double d,
            LocalDateTime t,
            LocalDate date
    ) {
        String info = "【系统-定时任务-方法】" +
                "desc: " + desc + "\n" +
                "timedTaskId: " + timedTaskId + "\n" +
                "isLog: " + isLog + "\n" +
                "l: " + l + "\n" +
                "f: " + f + "\n" +
                "d: " + d + "\n" +
                "t: " + t + "\n" +
                "date: " + date + "\n";
        System.out.println(info);

        if (isLog) {
            SysLog.info(info);
        }

        service.get(String.valueOf(timedTaskId));
        return ApiResponse.success(info);
    }

    public void test() {
//        demo(null, null, null, null,null,null,null,null);
    }
}
