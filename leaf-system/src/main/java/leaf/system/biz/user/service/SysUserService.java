package leaf.system.biz.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.auth.service.SysAuthService;
import leaf.system.biz.dept.domain.po.SysDeptPO;
import leaf.system.biz.dept.mapper.SysDeptMapper;
import leaf.system.biz.post.domain.po.SysPostPO;
import leaf.system.biz.post.mapper.SysPostMapper;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.enums.CommonEnum;
import leaf.system.util.base.StringUtil;
import leaf.system.biz.role.domain.po.SysRolePO;
import leaf.system.biz.role.domain.vo.SysRoleVO;
import leaf.system.biz.role.mapper.SysRoleMapper;
import leaf.system.biz.user.domain.dto.SysUserDTO;
import leaf.system.biz.user.domain.po.SysUserRolePO;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.biz.user.mapper.SysUserMapper;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.user.mapper.SysUserRoleMapper;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-用户模块 服务类
 *
 * @author LiuYF
 * @since 2026-04-11
 */
@Service
public class SysUserService {
    @Autowired
    private SysUserMapper mapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private SysPostMapper postMapper;
    @Autowired
    private SysAuthService authService;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysUserPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysUserPO>()
                        .select(
                                SysUserPO::getId, SysUserPO::getPostId, SysUserPO::getDeptId, SysUserPO::getName, SysUserPO::getAccount, SysUserPO::getPersonalSignature,
                                SysUserPO::getAvatar, SysUserPO::getBirthday, SysUserPO::getPhone, SysUserPO::getEmail,
                                SysUserPO::getRealName, SysUserPO::getIdcard, SysUserPO::getSex, SysUserPO::getIsDisable
                        )
                        .eq(SysUserPO::getId, id)
                        .last("limit 1")
        );

        if (po == null) {
            return ApiResponse.success(null);
        }

        SysUserVO vo = new SysUserVO(po);

        // 查询角色
        List<String> roleIdList = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRolePO>()
                        .select(SysUserRolePO::getRoleId)
                        .eq(SysUserRolePO::getUserId, vo.getId())
        ).stream().map(SysUserRolePO::getRoleId).toList();

        if (!CollectionUtils.isEmpty(roleIdList)) {
            List<SysRoleVO> roleList = roleMapper.selectList(
                    new LambdaQueryWrapper<SysRolePO>()
                            .in(SysRolePO::getId, roleIdList)
            ).stream().map(SysRoleVO::new).toList();
            vo.setRoleList(roleList);
        }
        return ApiResponse.success(vo);
    }

    /**
     * 获取分页
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysUserDTO dto) {
        // 主表条件构造器
        QueryWrapper<Object> queryWrapper = new QueryWrapper<>()
                .eq("a.ls_deleted", CommonEnum.YesNo.NO.getCode())
                .eq(StringUtils.isNotEmpty(dto.getId()), "a.user_id", dto.getId())
                .eq(dto.getSex() != null, "a.sex", dto.getSex())
                .apply(dto.getIsDisable() != null, "ifnull(a.is_disable, 0) = {0}", dto.getIsDisable())
                .eq(dto.getDeptId() != null, "a.dept_id", dto.getDeptId())
                .eq(dto.getPostId() != null, "a.post_id", dto.getPostId())
                .eq(StringUtils.isNotBlank(dto.getRoleId()), "b.role_id", dto.getRoleId())
                .notExists(StringUtils.isNotBlank(
                        dto.getNotRoleId()),
                        """
                            select 1
                            from sys_user aa
                            join sys_user_role ab
                                on aa.user_id = ab.user_id
                            where aa.ls_deleted = 0
                                and aa.user_id = a.user_id
                                and ab.role_id = {0}
                        """,
                        dto.getNotRoleId()
                )
                .likeRight(StringUtils.isNotBlank(dto.getDeptIdPath()), "c.id_path", dto.getDeptIdPath());

        if (dto.getIsEqual()) {
            queryWrapper
                    .eq(StringUtils.isNotEmpty(dto.getName()), "a.name", dto.getName())
                    .eq(StringUtils.isNotEmpty(dto.getAccount()), "a.account", dto.getAccount())
                    .eq(StringUtils.isNotEmpty(dto.getPhone()), "a.phone", dto.getPhone())
                    .eq(StringUtils.isNotEmpty(dto.getEmail()), "a.email", dto.getEmail())
                    .eq(StringUtils.isNotEmpty(dto.getRealName()), "a.real_name", dto.getRealName())
                    .eq(StringUtils.isNotEmpty(dto.getIdcard()), "a.idcard", dto.getIdcard());
        } else {
            queryWrapper
                    .like(StringUtils.isNotEmpty(dto.getName()), "a.name", dto.getName())
                    .like(StringUtils.isNotEmpty(dto.getAccount()), "a.account", dto.getAccount())
                    .like(StringUtils.isNotEmpty(dto.getPhone()), "a.phone", dto.getPhone())
                    .like(StringUtils.isNotEmpty(dto.getEmail()), "a.email", dto.getEmail())
                    .like(StringUtils.isNotEmpty(dto.getRealName()), "a.real_name", dto.getRealName())
                    .like(StringUtils.isNotEmpty(dto.getIdcard()), "a.idcard", dto.getIdcard());
        }

        queryWrapper.orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        Page<SysUserPO> mainPage = mapper.getPage(
                new Page<>(dto.getPageNum(), dto.getPageSize()),
                queryWrapper
        );
        List<SysUserPO> mainList = mainPage.getRecords();

        if (CollectionUtils.isEmpty(mainList)) {
            return ApiResponse.success(new ArrayList<>());
        }

        // 用户ID列表
        List<String> idList = new ArrayList<>();
        // 岗位ID列表
        List<Integer> postIdList = new ArrayList<>();
        // 部门ID列表
        List<Integer> deptIdList = new ArrayList<>();

        for (SysUserPO userPO : mainList) {
            idList.add(userPO.getId());

            if (userPO.getPostId() != null) {
                postIdList.add(userPO.getPostId());
            }

            if (userPO.getDeptId() != null) {
                deptIdList.add(userPO.getDeptId());
            }
        }

        // 2. 查询用户角色信息
        List<SysUserRolePO> userRoleList = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRolePO>()
                        .select(SysUserRolePO::getUserId, SysUserRolePO::getRoleId)
                        .in(SysUserRolePO::getUserId, idList)
        );

        // 提取角色 ID 列表
        Set<String> roleIdList = userRoleList.stream().map(SysUserRolePO::getRoleId).collect(Collectors.toSet());
        // 用户ID -> 角色 ID 列表
        Map<String, List<String>> userRoleMap = userRoleList.stream()
                .collect(Collectors.groupingBy(
                        SysUserRolePO::getUserId,
                        Collectors.mapping(SysUserRolePO::getRoleId, Collectors.toList())
                ));
        // 角色 ID -> 角色
        Map<String, SysRoleVO> roleMap;

        // 3. 查询角色信息
        if (!CollectionUtils.isEmpty(roleIdList)) {
            List<SysRolePO> roleList = roleMapper.selectList(
                    new LambdaQueryWrapper<SysRolePO>()
                            .select(SysRolePO::getId, SysRolePO::getRoleName)
                            .in(SysRolePO::getId, roleIdList)
            );
            roleMap = roleList.stream().collect(Collectors.toMap(SysRolePO::getId, SysRoleVO::new));
        } else {
            roleMap = new HashMap<>();
        }

        // 4. 查询部门信息
        Map<String, String> deptMap;

        if (!CollectionUtils.isEmpty(deptIdList)) {
            deptMap = deptMapper.selectList(
                            new LambdaQueryWrapper<SysDeptPO>()
                                    .select(SysDeptPO::getId, SysDeptPO::getDeptName)
                                    .in(SysDeptPO::getId, deptIdList)
                                    .eq(SysDeptPO::getIsDisable, CommonEnum.YesNo.NO.getCode())
                    ).stream()
                    .collect(Collectors.toMap(SysDeptPO::getId, SysDeptPO::getDeptName));
        } else {
            deptMap = new HashMap<>();
        }

        // 5. 查询岗位信息
        Map<Integer, String> postMap;

        if (!CollectionUtils.isEmpty(postIdList)) {
            postMap = postMapper.selectList(
                    new LambdaQueryWrapper<SysPostPO>()
                            .select(SysPostPO::getId, SysPostPO::getPostName)
                            .in(SysPostPO::getId, postIdList)
                            .eq(SysPostPO::getIsDisable, CommonEnum.YesNo.NO.getCode())
            ).stream()
                    .collect(Collectors.toMap(SysPostPO::getId, SysPostPO::getPostName));
        } else {
            postMap = new HashMap<>();
        }

        // 6. 组装: 用户 + 角色 + 部门 + 岗位
        List<SysUserVO> result = mainList.stream().map(main -> {
            SysUserVO userVO = new SysUserVO(main);

            // 数据脱敏
            userVO.setPhone(StringUtil.mask(main.getPhone(), 3, 9, '*'));
            userVO.setEmail(StringUtil.mask(main.getEmail(), 0, 4, '*'));
            userVO.setRealName(StringUtil.mask(main.getRealName(), 1, 2, '*'));
            userVO.setIdcard(StringUtil.mask(main.getIdcard(), 6, 16, '*'));

            List<String> thisRoleIdList = userRoleMap.get(main.getId());

            if (!CollectionUtils.isEmpty(thisRoleIdList)) {
                List<SysRoleVO> roleList = new ArrayList<>();
                List<String> roleNameList = new ArrayList<>();

                thisRoleIdList.forEach(roleId -> {
                    SysRoleVO roleVO = roleMap.get(roleId);
                    roleList.add(roleVO);
                    roleNameList.add(roleVO.getRoleName());
                });

                userVO.setRoleList(roleList);
                userVO.setRole(String.join(" | ", roleNameList));
            }

            userVO.setPost(postMap.get(main.getPostId()));
            userVO.setDept(deptMap.get(String.valueOf(main.getDeptId())));
            return userVO;
        }).collect(Collectors.toList());
        return ApiResponse.success(result).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysUserDTO dto) {
        SysUserPO po = new SysUserPO();
        po.setPostId(dto.getPostId());
        po.setDeptId(dto.getDeptId());
        po.setName(dto.getName());
        po.setAccount(dto.getAccount());
        po.setPassword(SysUserManager.md5Pwd(dto.getPassword()));
        po.setPersonalSignature(dto.getPersonalSignature());
        po.setAvatar(dto.getAvatar());
        po.setBirthday(dto.getBirthday());
        po.setPhone(dto.getPhone());
        po.setEmail(dto.getEmail());
        po.setRealName(dto.getRealName());
        po.setIdcard(dto.getIdcard());
        po.setSex(dto.getSex());
        po.setIsDisable(dto.getIsDisable());
        int n = mapper.insert(po);

        // 添加用户角色
        if (n > 0 && !CollectionUtils.isEmpty(dto.getRoleIdList())) {
            List<SysUserRolePO> userRoleList = dto.getRoleIdList().stream().map(roleId -> {
                SysUserRolePO userRolePO = new SysUserRolePO();
                userRolePO.setUserId(po.getId());
                userRolePO.setRoleId(roleId);
                return userRolePO;
            }).toList();
            userRoleMapper.insert(userRoleList, 500);
            return ApiResponse.success(new SysUserVO(po));
        }
        return n > 0 ? ApiResponse.success(new SysUserVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysUserDTO dto) {
        if ("1".equals(dto.getId())) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getPostId, dto.getPostId())
                        .set(SysUserPO::getDeptId, dto.getDeptId())
                        .set(SysUserPO::getName, dto.getName())
                        .set(SysUserPO::getAccount, dto.getAccount())
                        .set(SysUserPO::getPersonalSignature, dto.getPersonalSignature())
                        .set(SysUserPO::getAvatar, dto.getAvatar())
                        .set(SysUserPO::getBirthday, dto.getBirthday())
                        .set(SysUserPO::getPhone, dto.getPhone())
                        .set(SysUserPO::getEmail, dto.getEmail())
                        .set(SysUserPO::getRealName, dto.getRealName())
                        .set(SysUserPO::getIdcard, dto.getIdcard())
                        .set(SysUserPO::getSex, dto.getSex())
                        .set(SysUserPO::getIsDisable, dto.getIsDisable())
                        .set(SysUserPO::getLsUpdateTime, LocalDateTime.now())
                        .set(SysUserPO::getLsUpdateBy, backendLoginId)
                        .eq(SysUserPO::getId, dto.getId())
        );

        if (n > 0) {
            if (!CollectionUtils.isEmpty(dto.getRoleIdList())) {
                userRoleMapper.delete(
                        new LambdaUpdateWrapper<SysUserRolePO>()
                                .eq(SysUserRolePO::getUserId, dto.getId())
                );

                List<SysUserRolePO> userRoleList = dto.getRoleIdList().stream().map(roleId -> {
                    SysUserRolePO userRolePO = new SysUserRolePO();
                    userRolePO.setUserId(dto.getId());
                    userRolePO.setRoleId(roleId);
                    return userRolePO;
                }).toList();
                userRoleMapper.insert(userRoleList, 500);
            }

            // 重置登录用户
            authService.clearRedisLoginUser(dto.getId());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        if ("1".equals(id)) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        // 删除用户角色
        userRoleMapper.delete(
                new LambdaUpdateWrapper<SysUserRolePO>()
                        .eq(SysUserRolePO::getUserId, id)
        );

        int n = mapper.delete(
                new LambdaQueryWrapper<SysUserPO>()
                        .eq(SysUserPO::getId, id)
        );

        if (n > 0) {
            // 重置登录用户
            authService.clearRedisLoginUser(id);
            return ApiResponse.success();
        }

        return ApiResponse.error("操作失败");
    }

    /**
     * 批量删除
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse batchDelete(SysUserDTO dto) {
        if (CollectionUtils.isEmpty(dto.getIdList())) {
            return ApiResponse.error("ID列表不能为空");
        }

        if (dto.getIdList().contains("1")) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        // 删除用户角色
        userRoleMapper.delete(
                new LambdaUpdateWrapper<SysUserRolePO>()
                        .in(SysUserRolePO::getUserId, dto.getIdList())
        );

        int n = mapper.delete(
                new LambdaQueryWrapper<SysUserPO>()
                        .in(SysUserPO::getId, dto.getIdList())
        );

        if (n > 0) {
            // 重置登录用户
            authService.clearRedisLoginUser(dto.getIdList());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改是否禁用
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse updateIsDisable(SysUserDTO dto) {
        if ("1".equals(dto.getId())) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        String isDisable = CommonEnum.YesNo.YES.eq(dto.getIsDisable()) ? CommonEnum.YesNo.YES.getCode() : CommonEnum.YesNo.NO.getCode();
        LambdaUpdateWrapper<SysUserPO> wrapper = new LambdaUpdateWrapper<SysUserPO>()
                .set(SysUserPO::getIsDisable, isDisable)
                .eq(SysUserPO::getId, dto.getId());

        if (CommonEnum.YesNo.YES.eq(dto.getIsDisable())) {
            wrapper.setSql("token_version = token_version + 1");
        }

        int n = mapper.update(wrapper);

        if (n > 0) {
            // 重置登录用户
            authService.clearRedisLoginUser(dto.getId());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 重置密码
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse resetPwd(SysUserDTO dto) {
        if ("1".equals(dto.getId())) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        if (StringUtils.isEmpty(dto.getPassword())) {
            return ApiResponse.error("密码不能为空");
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getPassword, SysUserManager.md5Pwd(dto.getPassword()))
                        .setSql("token_version = token_version + 1")
                        .eq(SysUserPO::getId, dto.getId())
        );

        if (n > 0) {
            // 重置登录用户
            authService.clearRedisLoginUser(dto.getId());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改个人信息
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse updatePersonal(SysUserDTO dto) {
        if (StringUtils.isBlank(dto.getName())) {
            return ApiResponse.error("昵称不能为空");
        }

        String id = SysUserManager.getLoginId();
        int update = mapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getName, dto.getName())
                        .set(SysUserPO::getPersonalSignature, dto.getPersonalSignature())
                        .set(SysUserPO::getBirthday, dto.getBirthday())
                        .set(SysUserPO::getSex, dto.getSex())
                        .eq(SysUserPO::getId, id)
        );
        return update > 0 ? ApiResponse.success() : ApiResponse.error("修改失败");
    }

    /**
     * 修改密码
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse updatePassword(SysUserDTO dto) {
        if (StringUtils.isBlank(dto.getOldPassword())) {
            return ApiResponse.error("原密码不能为空");
        }

        if (StringUtils.isBlank(dto.getPassword())) {
            return ApiResponse.error("密码不能为空");
        }

        if (dto.getOldPassword().equals(dto.getPassword())) {
            return ApiResponse.error("新密码不能与原密码相同");
        }

        String id = SysUserManager.getLoginId();

        // 校验原密码
        SysUserPO user = mapper.selectOne(
                new LambdaQueryWrapper<SysUserPO>()
                        .select(SysUserPO::getId)
                        .eq(SysUserPO::getId, id)
                        .eq(SysUserPO::getPassword, SysUserManager.md5Pwd(dto.getOldPassword()))
                        .last("limit 1")
        );

        if (user == null) {
            return ApiResponse.error("原密码错误");
        }

        // 修改密码
        int update = mapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getPassword, SysUserManager.md5Pwd(dto.getPassword()))
                        .setSql("pwd_update_date = now()")
                        .eq(SysUserPO::getId, id)
        );
        return update > 0 ? ApiResponse.success() : ApiResponse.error("修改密码失败");
    }

    /**
     * 修改头像
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    public ApiResponse updateAvatar(SysUserDTO dto) {
        String id = SysUserManager.getLoginId();
        int n = mapper.update(
                new LambdaUpdateWrapper<SysUserPO>()
                        .set(SysUserPO::getAvatar, dto.getAvatar())
                        .eq(SysUserPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("修改失败");
    }

    /**
     * 根据用户 ids 查询用户列表
     *
     * @param ids ids
     * @return 用户列表
     */
    public List<SysUserPO> getUserListByIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }

        return mapper.selectList(new LambdaQueryWrapper<SysUserPO>()
                .select(SysUserPO::getId, SysUserPO::getName)
                .in(SysUserPO::getId, ids));
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private String getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return "a.user_id";
        }
        return switch (fieldName) {
            case "id" -> "a.user_id";
            case "birthday" -> "a.birthday";
            case "sex" -> "a.sex";
            case "phone" -> "a.phone";
            case "email" -> "a.email";
            // 默认排序字段
            default -> "a.user_id";
        };
    }
}
