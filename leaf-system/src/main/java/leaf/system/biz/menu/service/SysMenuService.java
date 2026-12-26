package leaf.system.biz.menu.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.annotate.DistributedLock;
import leaf.system.biz.user.service.SysUserRoleService;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.enums.CommonEnum;
import leaf.system.biz.menu.domain.SysMenu;
import leaf.system.biz.menu.domain.dto.SysMenuDTO;
import leaf.system.biz.role.domain.po.SysRoleMenuPO;
import leaf.system.biz.role.mapper.SysRoleMenuMapper;
import leaf.system.biz.menu.mapper.SysMenuMapper;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.model.ApiResponse;
import leaf.system.core.SysUserManager;
import leaf.system.biz.menu.domain.po.SysMenuPO;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.menu.domain.vo.SysMenuVO;
import leaf.system.biz.user.service.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-菜单模块 服务类
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Service
public class SysMenuService {
    @Autowired
    private SysMenuMapper mapper;
    @Autowired
    private SysUserService userService;
    @Autowired
    private SysUserRoleService userRoleService;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    /**
     * 获取角色菜单树
     *
     * @return ApiResponse
     */
    public ApiResponse getRoleMenuTree() {
        // 1. 获取用户角色列表
        List<String> roleIdList = userRoleService.getRoleIdList(List.of(SysUserManager.getLoginId()));

        if (CollectionUtils.isEmpty(roleIdList)) {
            return ApiResponse.success(new ArrayList<>());
        }

        // 查询菜单
        List<SysMenuPO> menuList;

        if (roleIdList.contains("1"))
        // 如果角色id为1，则显示所有权限
        {
            menuList = mapper.selectList(
                    new LambdaQueryWrapper<SysMenuPO>()
                            .select(
                                    SysMenuPO::getId, SysMenuPO::getParentMenuId, SysMenuPO::getActiveMenuId,
                                    SysMenuPO::getMenuName, SysMenuPO::getIcon, SysMenuPO::getUrl, SysMenuPO::getComponent,
                                    SysMenuPO::getLink, SysMenuPO::getType,
                                    SysMenuPO::getIsShow, SysMenuPO::getPageCachable
                            )
                            .orderByDesc(SysMenuPO::getSort)
            );
        }
        // 否则，只显示当前用户权限的菜单（根据菜单id去重）
        else {
            menuList = mapper.getByRole(roleIdList, Arrays.asList("1", "2", "3", "4", "5"));
        }

        List<SysMenuVO> voList = menuList.stream().map(SysMenuVO::new).collect(Collectors.toList());
        return ApiResponse.success(list2Tree(voList));
    }

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysMenuPO sysMenuPO = mapper.selectOne(
                new LambdaQueryWrapper<SysMenuPO>()
                        .select(
                                SysMenuPO::getId, SysMenuPO::getParentMenuId, SysMenuPO::getActiveMenuId,
                                SysMenuPO::getMenuName, SysMenuPO::getIcon, SysMenuPO::getUrl, SysMenuPO::getComponent,
                                SysMenuPO::getLink, SysMenuPO::getType, SysMenuPO::getPermissionKey, SysMenuPO::getIsShow,
                                SysMenuPO::getPageCachable, SysMenuPO::getSort, SysMenuPO::getMemo
                        )
                        .eq(SysMenuPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysMenuVO(sysMenuPO));
    }

    /**
     * 获取分页
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysMenuDTO dto) {
        // 条件构造器
        LambdaQueryWrapper<SysMenuPO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(
                        SysMenuPO::getId, SysMenuPO::getParentMenuId, SysMenu::getActiveMenuId, SysMenuPO::getMenuName, SysMenuPO::getIcon,
                        SysMenuPO::getUrl, SysMenuPO::getComponent, SysMenuPO::getLink, SysMenuPO::getType, SysMenuPO::getPermissionKey,
                        SysMenuPO::getIsShow, SysMenuPO::getPageCachable, SysMenuPO::getSort, SysMenuPO::getMemo,
                        SysMenuPO::getLsCreateTime, SysMenuPO::getLsCreateBy, SysMenuPO::getLsUpdateTime, SysMenuPO::getLsUpdateBy
                )
                .eq(StringUtils.isNotBlank(dto.getId()), SysMenuPO::getId, dto.getId())
                .like(StringUtils.isNotBlank(dto.getMenuName()), SysMenuPO::getMenuName, dto.getMenuName())
                .like(StringUtils.isNotBlank(dto.getType()), SysMenuPO::getType, dto.getType())
                .like(StringUtils.isNotBlank(dto.getIsShow()), SysMenuPO::getIsShow, dto.getIsShow())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表分页
        Page<SysMenuPO> mainPage = mapper.selectPage(this.buildPage(dto), queryWrapper);
        List<SysMenuPO> mainList = mainPage.getRecords();

        if (CollectionUtils.isEmpty(mainList)) {
            return ApiResponse.success(new ArrayList<>());
        }

        // 提取父 ids、创建用户/更新用户 ids
        List<String> parentIds = new ArrayList<>();
        Set<String> userIds = new HashSet<>();

        mainList.forEach(main -> {
            parentIds.add(main.getParentMenuId());
            userIds.add(main.getLsCreateBy());
            userIds.add(main.getLsUpdateBy());
        });

        // 查询父级菜单
        List<SysMenuPO> parentMenuList = mapper.selectList(
                new LambdaQueryWrapper<SysMenuPO>()
                        .select(SysMenuPO::getId, SysMenuPO::getMenuName)
                        .in(SysMenuPO::getId, parentIds)
        );
        // Key -> id  value -> menuName
        Map<String, String> parentMenuMap = parentMenuList.stream()
                .collect(Collectors.toMap(
                        SysMenuPO::getId,
                        SysMenuPO::getMenuName,
                        (oldVal, newVal) -> oldVal  // 出现重复取旧值
                ));

        // 查询用户
        List<SysUserPO> userList = userService.getUserListByIds(new ArrayList<>(userIds));
        // 用户 ID -> 用户名称
        Map<String, String> userMap = userList.stream()
                .collect(Collectors.toMap(
                        SysUserPO::getId,
                        SysUserPO::getName,
                        (oldVal, newVal) -> oldVal  // 出现重复取旧值
                ));

        List<SysMenuVO> result = new ArrayList<>();
        // 组装：主表 + 父级菜单 + 用户
        mainList.forEach(main -> {
            SysMenuVO vo = new SysMenuVO(main);
            result.add(vo);

            vo.setParentMenuName(parentMenuMap.get(main.getParentMenuId()));
            vo.setCreateUserName(userMap.get(main.getLsCreateBy()));
            vo.setUpdateUserName(userMap.get(main.getLsUpdateBy()));
        });

        return ApiResponse.success(result).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysMenuDTO dto) {
        SysMenuPO po = new SysMenuPO();
        po.setMenuName(dto.getMenuName());
        po.setParentMenuId(dto.getParentMenuId());
        po.setActiveMenuId(dto.getActiveMenuId());
        po.setIcon(dto.getIcon());
        po.setUrl(dto.getUrl());
        po.setComponent(dto.getComponent());
        po.setLink(dto.getLink());
        po.setType(dto.getType());
        po.setPermissionKey(dto.getPermissionKey());
        po.setIsShow(dto.getIsShow());
        po.setPageCachable(dto.getPageCachable());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);

        if (n > 0) {
            int updateSort = mapper.update(
                    new LambdaUpdateWrapper<SysMenuPO>()
                            .set(SysMenuPO::getSort, po.getId())
                            .eq(SysMenuPO::getId, po.getId())
            );

            SysMenuVO result = new SysMenuVO(po);
            result.setSort(result.getId());
            return updateSort > 0 ? ApiResponse.success(result) : ApiResponse.error("操作失败");
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysMenuDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isBlank(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        if (dto.getId().equals(dto.getParentMenuId())) {
            return ApiResponse.error("父级菜单不能为当前菜单");
        }

        // 修改数据
        int n = mapper.update(
                new LambdaUpdateWrapper<SysMenuPO>()
                        .set(SysMenuPO::getMenuName, dto.getMenuName())
                        .set(SysMenuPO::getParentMenuId, dto.getParentMenuId())
                        .set(SysMenuPO::getActiveMenuId, dto.getActiveMenuId())
                        .set(SysMenuPO::getIcon, dto.getIcon())
                        .set(SysMenuPO::getUrl, dto.getUrl())
                        .set(SysMenuPO::getComponent, dto.getComponent())
                        .set(SysMenuPO::getLink, dto.getLink())
                        .set(SysMenuPO::getType, dto.getType())
                        .set(SysMenuPO::getPermissionKey, dto.getPermissionKey())
                        .set(SysMenuPO::getIsShow, dto.getIsShow())
                        .set(SysMenuPO::getPageCachable, dto.getPageCachable())
                        .set(SysMenuPO::getMemo, dto.getMemo())
                        .set(SysMenuPO::getLsUpdateTime, LocalDateTime.now())
                        .set(SysMenuPO::getLsUpdateBy, backendLoginId)
                        .eq(SysMenuPO::getId, dto.getId())
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        // 删除角色菜单
        roleMenuMapper.delete(
                new LambdaUpdateWrapper<SysRoleMenuPO>()
                        .eq(SysRoleMenuPO::getMenuId, id)
        );

        int n = mapper.delete(
                new LambdaUpdateWrapper<SysMenuPO>()
                        .eq(SysMenuPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 修改是否显示
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    public ApiResponse updateIsShow(SysMenuDTO dto) {
        if (StringUtils.isEmpty(dto.getIsShow())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }
        if (StringUtils.isEmpty(dto.getIsShow())) {
            dto.setIsShow(CommonEnum.YesNo.NO.getCode());
        }

        int update = mapper.update(
                new LambdaUpdateWrapper<SysMenuPO>()
                        .set(SysMenuPO::getIsShow, dto.getIsShow())
                        .eq(SysMenuPO::getId, dto.getId())
        );

        if (update > 0) {
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 排序
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @DistributedLock(
            name = "ls-menu-sort",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse sort(SysMenuDTO dto) {
        synchronized (this) {
            if(StringUtils.isEmpty(dto.getId())) {
                return ApiResponse.error(ResponseMessage.ID_EMPTY);
            }

            if(StringUtils.isEmpty(dto.getNewSort())) {
                return ApiResponse.error("新排序不能为空");
            }
            
            // 1. 获取当前菜单
            SysMenuPO currentMenuPO = mapper.selectOne(
                    new LambdaQueryWrapper<SysMenuPO>()
                            .select(SysMenuPO::getId, SysMenuPO::getSort)
                            .eq(SysMenuPO::getId, dto.getId())
            );

            if(currentMenuPO == null) {
                return ApiResponse.error("当前菜单不存在");
            }

            int sort, newSort;

            try {
                sort = Integer.parseInt(currentMenuPO.getSort());
                newSort = Integer.parseInt(dto.getNewSort());
            } catch (Exception e) {
                return ApiResponse.error("排序字段格式有误");
            }

            if (sort < newSort)
            // 2. 向上移
            {
                // 查询最大排序
                int maxSort = mapper.getMaxSort();

                if (sort >= maxSort) {
                    return ApiResponse.error("排序失败，这已经是第一条数据");
                }

                // 2.1 将 > 当前排序 和 <= 新排序 的数据排序 -1
                mapper.updateSortReduce(sort, newSort);
            } else if (sort > newSort)
            // 3. 向下移
            {
                if (sort <= 1) {
                    return ApiResponse.error("排序失败，这已经是最后一条数据");
                }

                // 3.1 将 < 当前排序 和 >= 新排序 的数据排序 +1
                mapper.updateSortAdd(sort, newSort);
            }

            // 4. 将当前菜单的排序更新为 新排序 和 父级菜单ID
            mapper.update(
                    new SysMenuPO(),
                    new LambdaUpdateWrapper<SysMenuPO>()
                            .set(SysMenuPO::getSort, dto.getNewSort())
                            .set(StringUtils.isNotBlank(dto.getParentMenuId()), SysMenuPO::getParentMenuId, dto.getParentMenuId())
                            .eq(SysMenuPO::getId, dto.getId())
            );
            return ApiResponse.success();
        }
    }

    /**
     * 获取树
     *
     * @return ApiResponse
     */
    public ApiResponse getTree() {
        // 查询所有菜单列表
        List<SysMenuVO> list = mapper.selectList(
                new LambdaQueryWrapper<SysMenuPO>()
                        .select(SysMenuPO::getId, SysMenuPO::getParentMenuId, SysMenuPO::getMenuName, SysMenuPO::getType, SysMenuPO::getSort)
                        .orderByDesc(SysMenuPO::getSort)
        ).stream().map(SysMenuVO::new).toList();
        return ApiResponse.success(this.list2Tree(list));
    }

    /**
     * 构建分页对象
     *
     * @param dto SysMenuDTO
     */
    private Page<SysMenuPO> buildPage(SysMenuDTO dto) {
        try {
            return new Page<>(Long.parseLong(dto.getPageNum()), Long.parseLong(dto.getPageSize()));
        } catch (Exception e) {
            return new Page<>(1, 10);
        }
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysMenuPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysMenuPO::getSort;
        }
        return switch (fieldName) {
            case "id" -> SysMenuPO::getId;
            case "lsCreateTime" -> SysMenuPO::getLsCreateTime;
            case "lsUpdateTime" -> SysMenuPO::getLsUpdateTime;
            case "sort" -> SysMenuPO::getSort;
            case "menuName" -> SysMenuPO::getMenuName;
            case "parentMenuId" -> SysMenuPO::getParentMenuId;
            case "type" -> SysMenuPO::getType;
            case "permissionKey" -> SysMenuPO::getPermissionKey;
            case "isShow" -> SysMenuPO::getIsShow;
            case "pageCachable" -> SysMenuPO::getPageCachable;
            // 默认排序字段
            default -> SysMenuPO::getSort;
        };
    }

    /**
     * 将扁平化数组转为树结构（循环） 时间复杂度：O(n^2)；空间复杂度：O(n)
     *
     * @param source 源数据
     * @return 转换后的树结构
     */
    private List<SysMenuVO> list2Tree(List<SysMenuVO> source) {
        List<SysMenuVO> result = new ArrayList<>();

        source.forEach(item -> {
            // 根节点直接放入结果
            if (StringUtils.isEmpty(item.getParentMenuId())) {
                result.add(item);
            }

            // 再次遍历所有节点，将子节点放进去
            source.forEach(child -> {
                if (item.getChildren() == null) {
                    item.setChildren(new ArrayList<>());
                }

                if (item.getId().equals(child.getParentMenuId())) {
                    item.getChildren().add(child);
                }
            });
        });
        return result;
    }
}
