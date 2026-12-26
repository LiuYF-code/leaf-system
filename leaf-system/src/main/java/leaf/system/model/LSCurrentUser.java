package leaf.system.model;

import leaf.system.biz.user.domain.vo.SysUserVO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 系统-当前线程用户实体类
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Setter
@Getter
@NoArgsConstructor
@ToString
public class LSCurrentUser {
    /**
     * 后台用户
     */
    private SysUserVO user;

    /**
     * 构造器
     *
     * @param user 后台用户
     */
    public LSCurrentUser(SysUserVO user) {
        this.user = user;
    }

    /**
     * 获取后台用户ID
     *
     * @return 后台用户ID
     */
    public String getId() {
        return user == null ? null : user.getId();
    }
}
