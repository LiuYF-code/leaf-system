package leaf.system.biz.auth.service;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import leaf.system.biz.auth.domain.vo.SysAuthUserVO;
import leaf.system.biz.dept.domain.po.SysDeptPO;
import leaf.system.biz.dept.mapper.SysDeptMapper;
import leaf.system.biz.loginlog.service.SysLoginLogService;
import leaf.system.biz.menu.mapper.SysMenuMapper;
import leaf.system.biz.post.domain.po.SysPostPO;
import leaf.system.biz.post.mapper.SysPostMapper;
import leaf.system.constant.SysRedisKeyConstant;
import leaf.system.enums.CommonEnum;
import leaf.system.util.*;
import leaf.system.util.base.RdmUtil;
import leaf.system.util.base.StringUtil;
import leaf.system.biz.auth.domain.dto.SysAuthDTO;
import leaf.system.biz.config.service.SysConfigService;
import leaf.system.biz.role.domain.vo.SysRoleVO;
import leaf.system.biz.role.mapper.SysRoleMapper;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.biz.user.mapper.SysUserMapper;
import leaf.system.biz.user.mapper.SysUserRoleMapper;
import leaf.system.core.SysUserManager;
import leaf.system.constant.SysConfigKeyConstant;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 系统-认证模块 服务类
 *
 * @author LiuYF
 * @since 2026-04-11
 */
@Service
public class SysAuthService {
    /**
     * 系统环境
     */
    @Autowired
    private Environment environment;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysMenuMapper menuMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private SysPostMapper postMapper;
    @Autowired
    private SysConfigService configService;
    @Autowired
    private SysLoginLogService loginLogService;

    /**
     * 登录
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse login(SysAuthDTO dto) {
        if (StringUtils.isEmpty(dto.getAccount()) || StringUtils.isEmpty(dto.getPassword())) {
            return ApiResponse.error("账号或密码不能为空");
        }

        if (dto.getPassword() != null) {
            dto.setPassword(CryptoUtil.RSA.decrypt(dto.getPassword()));
        }

        // 开启验证码校验
        if(CommonEnum.YesNo.YES.eq(configService.getConfig(SysConfigKeyConstant.LS_ENABLE_BACKEND_LOGIN_VALID))) {
            int result = this.checkValidateCode(dto.getValidateParam(), dto.getCaptcha());

            if (result == 2)
            // 验证码错误
            {
                return ApiResponse.error("验证码有误");
            }
            // 验证超时
            else if(result == 3) {
                return ApiResponse.error("验证超时，请刷新验证码后重新验证");
            }
        }

        String password = SysUserManager.md5Pwd(dto.getPassword());

        // 1. 查询用户ID
        SysUserPO user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUserPO>()
                        .select(
                                SysUserPO::getId,
                                SysUserPO::getPassword,
                                SysUserPO::getIsDisable,
                                SysUserPO::getTokenVersion
                        )
                        .eq(SysUserPO::getAccount, dto.getAccount())
        );

        if (user == null) {
            return ApiResponse.error("账号或密码错误");
        }

        // 比对密码
        if (password == null || !password.equals(user.getPassword())) {
            // 记录登录日志
            loginLogService.write(user.getId(), dto.getAccount(), "2", "密码错误");
            return ApiResponse.error("账号或密码错误");
        }

        if (CommonEnum.YesNo.YES.eq(user.getIsDisable())) {
            return ApiResponse.error("账号已被禁用");
        }

        long time = -1;

        // 2. 查询用户角色
        List<String> roleIdList = userRoleMapper.getRoleIdListByUser(List.of(user.getId()), true);

        if (CollectionUtils.isEmpty(roleIdList)) {
            return ApiResponse.error("账号无权限");
        }

        if(dto.getIsSaveLoginStatus()) {
            // 登录有效时间
            BigDecimal validTime = StringUtil.eval(configService.getConfig(SysConfigKeyConstant.LS_BACKEND_LOGIN_VALID_TIME));

            if (validTime != null) {
                time = validTime.longValue() * 1000;
            }
        }
        SysUserManager.setBackendLogin(user.getId(), time, user.getTokenVersion());

        // 修改登录IP 和 登录时间
        userMapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getLoginIp, ClientIpUtil.getClientIp(HttpUtil.request()))
                        .set(SysUserPO::getLoginTime, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                        .eq(SysUserPO::getId, user.getId())
        );

        // 记录登录日志
        loginLogService.write(user.getId(), dto.getAccount(), "1", "账号密码登录");

        // 重置登录用户
        this.clearRedisLoginUser(user.getId());
        return ApiResponse.success();
    }

    /**
     * 获取登录信息
     *
     * @return ApiResponse
     */
    public ApiResponse getLoginInfo() {
        String userId = SysUserManager.getLoginId();
        // 1. 查询用户信息
        SysUserPO userPO = userMapper.selectOne(
                new LambdaQueryWrapper<SysUserPO>()
                        .select(
                                SysUserPO::getName, SysUserPO::getAccount, SysUserPO::getPersonalSignature,
                                SysUserPO::getDeptId, SysUserPO::getPostId,
                                SysUserPO::getAvatar, SysUserPO::getBirthday, SysUserPO::getPhone, SysUserPO::getEmail, SysUserPO::getSex,
                                SysUserPO::getLoginTime, SysUserPO::getLoginIp
                        )
                        .eq(SysUserPO::getId, userId)
                        .last("limit 1")
        );

        if (userPO == null) {
            return ApiResponse.error("未登录");
        }

        SysUserVO userVO = new SysUserVO(userPO);

        // 2. 查询用户角色列表
        List<SysRoleVO> roleList = roleMapper.listByUserId(userId)
                .stream().map(SysRoleVO::new).toList();
        userVO.setRoleList(roleList);

        // 3. 查询部门信息
        SysDeptPO deptPO = deptMapper.selectOne(
                new LambdaQueryWrapper<SysDeptPO>()
                        .select(SysDeptPO::getDeptName)
                        .eq(SysDeptPO::getId, userPO.getDeptId())
        );

        if (deptPO != null) {
            userVO.setDept(deptPO.getDeptName());
        }

        // 4. 查询岗位信息
        SysPostPO postPO = postMapper.selectOne(
                new LambdaQueryWrapper<SysPostPO>()
                        .select(SysPostPO::getPostName)
                        .eq(SysPostPO::getId, userPO.getPostId())
        );

        if (postPO != null) {
            userVO.setPost(postPO.getPostName());
        }
        return ApiResponse.success(userVO);
    }

    /**
     * 获取验证码
     *
     * @return ApiResponse
     */
    public ApiResponse getValidateCode() {
        // 生成四位验证码
        String text = RandomUtil.randomNumbers(4);
        // 定义图形验证码的长、宽、验证码位数、干扰线数量
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(125, 43, 4, 80);
        // 设置背景颜色
        lineCaptcha.setBackground(new Color(230, 244, 255));
        // 生成图片
        Image image = lineCaptcha.createImage(text);
        // 转为base64
        String base64Code = ImgUtil.toBase64(image, "jpg");
        String validateParam = "lsvc_" + text + "_"+ System.currentTimeMillis() + "_" + RdmUtil.str(10, StringUtil.CHAR);
        // 有效时间，默认 180 秒
        int duration = 180;

        try {
            duration = Integer.parseInt(environment.getProperty("leaf.validateCode.duration", "180"));
        } catch(Exception ignored) {}

        if (duration == -1) {
            redisUtil.set(redisUtil.getFullKey(SysRedisKeyConstant.REDIS_VALID_CODE_KEY, validateParam), text);
        } else {
            redisUtil.set(redisUtil.getFullKey(SysRedisKeyConstant.REDIS_VALID_CODE_KEY, validateParam), text, duration, TimeUnit.SECONDS);
        }

        Map<String, String> result = new HashMap<>();
        result.put("validateParam", CryptoUtil.AES.encryptCBC(validateParam));
        result.put("img", base64Code);
        return ApiResponse.success(result);
    }

    /**
     * 检查验证码
     *
     * @param validParam 验证参数
     * @param text 验证码
     * @return 1:验证成功 2:验证失败 3:验证超时
     */
    public int checkValidateCode(String validParam, String text) {
        validParam = CryptoUtil.AES.decryptCBC(validParam);

        if (validParam == null || validParam.isEmpty() || text == null || text.isEmpty()) {
            return 2;
        }

        String key = redisUtil.getFullKey(SysRedisKeyConstant.REDIS_VALID_CODE_KEY, validParam);
        String param = redisUtil.get(key);
        ;

        if (param == null) {
            return 3;
        }

        redisUtil.delete(key);

        // 全部转成小写后比较
        if (text.equalsIgnoreCase(param)) {
            return 1;
        } else {
            return 2;
        }
    }

    /**
     * 通过token获取用户ID，未登录则返回空
     *
     * @return 用户ID
     */
    public SysUserVO getUserIdByToken() {
        String tokenStr = ServletUtil.getCookie(HttpUtil.request(), SysUserManager.LS_TOKEN_KEY);
        SysUserManager.Token token = SysUserManager.parseToken(tokenStr);

        if (token == null) {
            return null;
        }

        // 名称校验
        if (!SysUserManager.LS_TOKEN_NAME.equals(token.name())) {
            return null;
        }

        // 登录时间时间戳
        long loginTime = token.loginTime();
        // 过期时间
        long expireTime;

        if (token.duration() == -1) {
            expireTime = loginTime + 24 * 60 * 60 * 1000L;
        } else {
            expireTime = loginTime + token.duration();
        }

        // 过期校验
        if (expireTime < System.currentTimeMillis()) {
            return null;
        }

        // 获取登录用户信息
        SysUserVO user = this.getLoginUser(token.userInfo().id());

        if (user == null) {
            return null;
        }

        // 版本校验
        if (!user.getTokenVersion().equals(token.userInfo().tokenVersion())) {
            return null;
        }
        return user;
    }

    /**
     * 获取登录用户
     *
     * @param userId 用户ID
     * @return SysUserVO {
     *     "id": "1",
     *     "tokenVersion": "1",
     *     "roleIdList": ["1"],
     *     "permissions": [""]
     * }
     */
    public SysUserVO getLoginUser(String userId) {
        String key = redisUtil.getFullKey(SysRedisKeyConstant.REDIS_AUTH_TOKEN_KEY, userId);
        // 从 redis 查询用户信息
        Object obj = redisUtil.get(key);
        SysAuthUserVO user = null;

        if (obj instanceof SysAuthUserVO) {
            user = (SysAuthUserVO) obj;
        }

        // 如果缓存没有则从数据库读取并写入缓存
        if (user == null) {
            // 1. 查询用户信息
            SysUserPO userPO = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUserPO>()
                            .select(
                                    SysUserPO::getId,
                                    SysUserPO::getDeptId,
                                    SysUserPO::getTokenVersion
                            )
                            .eq(SysUserPO::getId, userId)
                            .ne(SysUserPO::getIsDisable, CommonEnum.YesNo.YES.getCode())
                            .last("limit 1")
            );

            if (userPO == null) {
                return null;
            }

            user = new SysAuthUserVO();
            user.setId(userPO.getId());
            user.setDeptId(userPO.getDeptId());
            user.setTokenVersion(userPO.getTokenVersion());

            // 2. 获取用户角色列表
            List<String> roleIdList = userRoleMapper.getRoleIdListByUser(List.of(userId), false);
            user.setRoleIdList(roleIdList);

            // 3. 获取用户权限列表
            List<String> permissionKeyList = menuMapper.getPermissionKeyListByRole(roleIdList);
            user.setPermissions(permissionKeyList);

            // 缓存到 redis, 有效期 30 分钟
            redisUtil.set(key, user, 30, TimeUnit.MINUTES);
        }

        SysUserVO userVO = new SysUserVO();
        userVO.setId(user.getId());
        userVO.setDeptId(user.getDeptId());
        userVO.setTokenVersion(user.getTokenVersion());
        userVO.setRoleIdList(user.getRoleIdList());
        userVO.setPermissions(user.getPermissions());
        return userVO;
    }

    /**
     * 重置登录用户
     *
     * @param userId 用户ID
     * @return boolean
     */
    public boolean clearRedisLoginUser(String userId) {
        return redisUtil.delete(redisUtil.getFullKey(SysRedisKeyConstant.REDIS_AUTH_TOKEN_KEY, userId));
    }

    /**
     * 重置登录用户
     *
     * @param userIdList 用户ID列表
     */
    public void clearRedisLoginUser(List<String> userIdList) {
        if (CollectionUtils.isEmpty(userIdList)) {
            return;
        }

        // 批大小
        int batchSize = 1000;

        for (int i = 0; i < userIdList.size(); i += batchSize) {
            List<String> batch = userIdList.subList(i, Math.min(i + batchSize, userIdList.size()))
                    .stream()
                    .map(item -> redisUtil.getFullKey(SysRedisKeyConstant.REDIS_AUTH_TOKEN_KEY, item))
                    .toList();
            redisUtil.delete(batch);
        }
    }

    /**
     * 是否有权限
     *
     * @param permissionKey 权限key
     * @return boolean
     */
    public boolean hasPermission(String permissionKey) {
        // 用户角色列表
        List<String> roleIdList = new ArrayList<>();
        // 用户权限key列表
        List<String> permissionKeyList = new ArrayList<>();

        SysUserVO backendLogin = SysUserManager.getBackendLogin();

        if (backendLogin != null) {
            if (!CollectionUtils.isEmpty(backendLogin.getRoleIdList())) {
                roleIdList.addAll(backendLogin.getRoleIdList());
            }

            if (!CollectionUtils.isEmpty(backendLogin.getPermissions())) {
                permissionKeyList.addAll(backendLogin.getPermissions());
            }
        }

        if (CollectionUtils.isEmpty(roleIdList)) {
            return false;
        }

        // 超级管理员
        if (roleIdList.contains("1")) {
            return true;
        }

        // 鉴权
        return permissionKeyList.contains(permissionKey);
    }
}
