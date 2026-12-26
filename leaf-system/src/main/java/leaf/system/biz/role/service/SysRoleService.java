package leaf.system.biz.role.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.enums.CommonEnum;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.biz.role.domain.dto.SysRoleDTO;
import leaf.system.biz.role.domain.vo.SysRoleVO;
import leaf.system.biz.role.domain.po.SysRolePO;
import leaf.system.biz.role.mapper.SysRoleMapper;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-角色模块 服务类
 *
 * @author LiuYF
 * @since 2026-09-16
 */
@Service
public class SysRoleService {
    @Autowired
    private SysRoleMapper mapper;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysRolePO po = mapper.selectOne(
                new LambdaQueryWrapper<SysRolePO>()
                        .select(
                                SysRolePO::getId,
                                SysRolePO::getRoleName,
                                SysRolePO::getDataScope,
                                SysRolePO::getIsAllowLoginBackend,
                                SysRolePO::getIsDisable,
                                SysRolePO::getMemo
                        )
                        .eq(SysRolePO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysRoleVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysRoleDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysRoleDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysRolePO> queryWrapper = new LambdaQueryWrapper<SysRolePO>()
                .select(
                        SysRolePO::getId,
                        SysRolePO::getRoleName,
                        SysRolePO::getDataScope,
                        SysRolePO::getIsAllowLoginBackend,
                        SysRolePO::getIsDisable,
                        SysRolePO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getId()), SysRolePO::getId, dto.getId())
                .like(StringUtils.isNotEmpty(dto.getRoleName()), SysRolePO::getRoleName, dto.getRoleName())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysRolePO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysRoleVO> mainList = mainPage.getRecords().stream()
                .map(SysRoleVO::new)
                .collect(Collectors.toList());

        return ApiResponse.success(mainList).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysRoleDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysRoleDTO dto) {
        SysRolePO po = new SysRolePO();
        po.setRoleName(dto.getRoleName());
        po.setDataScope(dto.getDataScope());
        po.setIsAllowLoginBackend(dto.getIsAllowLoginBackend());
        po.setIsDisable(dto.getIsDisable());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);
        return n > 0 ? ApiResponse.success(new SysRoleVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysRoleDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysRoleDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysRolePO>()
                        .set(SysRolePO::getRoleName, dto.getRoleName())
                        .set(SysRolePO::getDataScope, dto.getDataScope())
                        .set(SysRolePO::getIsAllowLoginBackend, dto.getIsAllowLoginBackend())
                        .set(SysRolePO::getIsDisable, dto.getIsDisable())
                        .set(SysRolePO::getMemo, dto.getMemo())
                        .setSql("ls_update_time = now()")
                        .set(SysRolePO::getLsUpdateBy, backendLoginId)
                        .eq(SysRolePO::getId, dto.getId())
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        int n = mapper.delete(
                new LambdaQueryWrapper<SysRolePO>()
                        .eq(SysRolePO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysRolePO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysRolePO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysRolePO::getId;
            // 默认排序字段
            default -> SysRolePO::getId;
        };
    }
}
