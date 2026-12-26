package leaf.application;

import leaf.system.core.SysLog;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        // 当前模块的包
        "leaf.application",
        // leaf-system 的包
        "leaf.system",
        // model 包
        "leaf.model"
})
// @EnableMail
// 开启缓存
// @EnableCaching
public class LeafApplication {
    public static void main(String[] args) {
        SpringApplication.run(LeafApplication.class);
        SysLog.app("【系统启动类】 系统启动成功");
    }
}
