package leaf.system.config;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * mybatis 配置类
 *
 * @author LiuYF
 */
@Configuration
// 扫描 mapper 包
@MapperScan(value = "**.mapper", annotationClass = Mapper.class)
public class MybatisConfig {
}
