package leaf.system.biz.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import leaf.system.biz.auth.service.SysAuthService;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.biz.user.domain.dto.SysUserRoleDTO;
import leaf.system.biz.user.domain.po.SysUserRolePO;
import leaf.system.biz.user.mapper.SysUserRoleMapper;
import leaf.system.model.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统-用户-角色模块 服务类
 *
 * @author LiuYF
 * @since 2026-06-05
 */
@Service
public class SysUserRoleService {
    @Autowired
    private SysUserRoleMapper mapper;
    @Autowired
    private SysAuthService authService;

    /**
     * 批量添加
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse batchAdd(SysUserRoleDTO dto) {
        if (StringUtils.isBlank(dto.getRoleId())) {
            return ApiResponse.error("角色ID不能为空");
        }

        List<String> userIdList = dto.getUserIdList();

        if (CollectionUtils.isEmpty(userIdList)) {
            return ApiResponse.error("用户ID列表不能为空");
        }

        if (userIdList.contains("1")) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }

        // 分批处理数据并插入
        int batchSize = 1000;
        int total = userIdList.size();

        for (int i = 0; i < total; i += batchSize) {
            int end = Math.min(i + batchSize, total);
            List<String> batchUserIdList = userIdList.subList(i, end);

            List<SysUserRolePO> batchList = new ArrayList<>();

            batchUserIdList.forEach(userId -> {
                SysUserRolePO po = new SysUserRolePO();
                po.setRoleId(dto.getRoleId());
                po.setUserId(userId);
                batchList.add(po);
            });

            if (!CollectionUtils.isEmpty(batchList)) {
                mapper.batchAdd(batchList);
            }
        }
        // 重置登录用户
        authService.clearRedisLoginUser(userIdList);
        return ApiResponse.success();
    }

    /**
     * 批量删除
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    public ApiResponse batchDelete(SysUserRoleDTO dto) {
        if (StringUtils.isBlank(dto.getRoleId())) {
            return ApiResponse.error("角色ID不能为空");
        }

        if (CollectionUtils.isEmpty(dto.getUserIdList())) {
            return ApiResponse.error("用户ID列表不能为空");
        }

        if (dto.getUserIdList().contains("1")) {
            return ApiResponse.error(ResponseMessage.NOT_PERMISSION_OPERATION_USER);
        }


        int n = mapper.delete(
                new LambdaQueryWrapper<SysUserRolePO>()
                        .eq(SysUserRolePO::getRoleId, dto.getRoleId())
                        .in(SysUserRolePO::getUserId, dto.getUserIdList())
        );

        if (n > 0) {
            // 重置登录用户
            authService.clearRedisLoginUser(dto.getUserIdList());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 获取角色ID列表
     *
     * @param userIdList 用户ID列表
     * @return 角色ID列表
     */
    public List<String> getRoleIdList(List<String> userIdList) {
        if (CollectionUtils.isEmpty(userIdList)) {
            return new ArrayList<>();
        }
        return mapper.getRoleIdListByUser(userIdList, false);
    }
}
