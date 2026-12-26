package leaf.system.biz.role.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import leaf.system.biz.auth.service.SysAuthService;
import leaf.system.biz.user.domain.po.SysUserRolePO;
import leaf.system.biz.user.mapper.SysUserRoleMapper;
import leaf.system.enums.CommonEnum;
import leaf.system.constant.SysConfigKeyConstant;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.biz.config.service.SysConfigService;
import leaf.system.biz.menu.domain.po.SysMenuPO;
import leaf.system.biz.menu.mapper.SysMenuMapper;
import leaf.system.biz.role.domain.dto.SysRoleMenuDTO;
import leaf.system.biz.role.domain.po.SysRoleMenuPO;
import leaf.system.biz.role.mapper.SysRoleMenuMapper;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 系统-角色-菜单模块 服务类
 *
 * @author LiuYF
 * @since 2026-09-17
 */
@Service
public class SysRoleMenuService extends ServiceImpl<SysRoleMenuMapper, SysRoleMenuPO> {
    @Autowired
    private SysRoleMenuMapper mapper;
    @Autowired
    private SysMenuMapper menuMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysConfigService configService;
    @Autowired
    private SysAuthService authService;

    /**
     * 获取权限key列表
     *
     * @return ApiResponse
     */
    public ApiResponse getPermissionKeyList() {
        // 1. 查询配置: 是否显示无权限组件
        String isShowNotPerMissionComponent = configService.getConfig(SysConfigKeyConstant.LS_IS_SHOW_NOT_PERMISSION_COMPONENT);
        List<String> result;

        // 显示无权限组件直接返回所有权限
        if (CommonEnum.YesNo.YES.eq(isShowNotPerMissionComponent)) {
            result = menuMapper.selectList(
                            new LambdaQueryWrapper<SysMenuPO>()
                                    .select(SysMenuPO::getPermissionKey)
                                    .isNotNull(SysMenuPO::getPermissionKey)
                                    .ne(SysMenuPO::getPermissionKey, "")
                    ).stream()
                    .map(SysMenuPO::getPermissionKey)
                    .distinct()
                    .toList();;
            return ApiResponse.success(result);
        }

        // 2. 获取用户角色列表
        List<String> roleIdList = SysUserManager.getRoleIdList();

        // 3. 获取权限列表
        if (CollectionUtils.isEmpty(roleIdList)) {
            return ApiResponse.success(new ArrayList<>());
        }

        // 超级管理员返回所有权限
        if (roleIdList.contains("1")) {
            result = menuMapper.selectList(
                            new LambdaQueryWrapper<SysMenuPO>()
                                    .select(SysMenuPO::getPermissionKey)
                                    .isNotNull(SysMenuPO::getPermissionKey)
                                    .ne(SysMenuPO::getPermissionKey, "")
                    ).stream()
                    .map(SysMenuPO::getPermissionKey)
                    .distinct()
                    .toList();
            return ApiResponse.success(result);
        }

        result = menuMapper.getPermissionKeyListByRole(roleIdList);
        return ApiResponse.success(result);
    }

    /**
     * 通过角色ID获取菜单ID列表
     *
     * @param roleId 角色ID
     * @return ApiResponse 菜单ID列表
     */
    public ApiResponse getMenuIdListByRoleId(String roleId) {
        List<String> MenuIdList = mapper.selectList(
                        new LambdaQueryWrapper<SysRoleMenuPO>()
                                .select(SysRoleMenuPO::getMenuId)
                                .eq(SysRoleMenuPO::getRoleId, roleId)
                ).stream()
                .map(SysRoleMenuPO::getMenuId).toList();
        return ApiResponse.success(MenuIdList);
    }

    /**
     * 保存角色菜单
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse saveRoleMenuByRoleId(SysRoleMenuDTO dto) {
        if (StringUtils.isBlank(dto.getRoleId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        // 角色ID为1的角色直接跳过
        if ("1".equals(dto.getRoleId())) {
            return ApiResponse.success();
        }

        // 1. 先删除角色菜单
        mapper.delete(
                new LambdaUpdateWrapper<SysRoleMenuPO>()
                        .eq(SysRoleMenuPO::getRoleId, dto.getRoleId())
        );

        if (CollectionUtils.isEmpty(dto.getMenuList())) {
            return ApiResponse.success();
        }

        // 2. 分批插入角色菜单
        List<SysRoleMenuPO> batchList = dto.getMenuList().stream()
                .map(item -> {
                    SysRoleMenuPO po = new SysRoleMenuPO();
                    po.setRoleId(dto.getRoleId());
                    po.setMenuId(item);
                    return po;
                }).toList();
        boolean result = saveBatch(batchList, 1000);

        if (result) {
            // 3. 清除该角色的所有用户redis缓存
            List<String> userIdList = userRoleMapper.selectList(
                            new LambdaQueryWrapper<SysUserRolePO>()
                                    .select(SysUserRolePO::getUserId)
                                    .eq(SysUserRolePO::getRoleId, dto.getRoleId())
                    ).stream()
                    .map(SysUserRolePO::getUserId)
                    .toList();

            int batchSize = 1000;

            for (int i = 0; i < userIdList.size(); i += batchSize) {
                List<String> batchUserIdList = userIdList.subList(i, Math.min(i + batchSize, userIdList.size()));
                authService.clearRedisLoginUser(batchUserIdList);
            }
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }
}
